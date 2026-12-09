package com.farming.service;

import com.farming.entity.*;
import com.farming.repository.VoiceConversationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Core AgriVoice intelligence service: connects FarmCare database records, Plant Doctor scan context,
 * voice navigation intents, safety confirmation gates, and multilingual AI responses.
 */
@Service
public class AgriVoiceServiceImpl implements AgriVoiceService {

    private final AiGatewayClient aiClient;
    private final CropService cropService;
    private final PestService pestService;
    private final AdvisoryService advisoryService;
    private final OrganicSolutionService organicService;
    private final AwarenessArticleService articleService;
    private final VoiceConversationRepository conversationRepository;

    public AgriVoiceServiceImpl(AiGatewayClient aiClient,
                                CropService cropService,
                                PestService pestService,
                                AdvisoryService advisoryService,
                                OrganicSolutionService organicService,
                                AwarenessArticleService articleService,
                                VoiceConversationRepository conversationRepository) {
        this.aiClient = aiClient;
        this.cropService = cropService;
        this.pestService = pestService;
        this.advisoryService = advisoryService;
        this.organicService = organicService;
        this.articleService = articleService;
        this.conversationRepository = conversationRepository;
    }

    @Override
    @Transactional
    public VoiceReply handleMessage(String userMessage, String requestedLanguageCode,
                                    UserAccount currentUser, AgriVoiceSessionState sessionState) {
        String cleanInput = userMessage != null ? userMessage.trim() : "";
        SupportedLanguage targetLang = SupportedLanguage.fromCode(
                requestedLanguageCode != null ? requestedLanguageCode : sessionState.getSelectedLanguage());
        sessionState.setSelectedLanguage(targetLang.getBcp47Code());

        if (cleanInput.isEmpty()) {
            return new VoiceReply("Please speak or type a farming question.", targetLang.getBcp47Code(), null, false);
        }

        recordTurn(currentUser, sessionState, "USER", cleanInput, targetLang.getBcp47Code(), null);

        // 1. Check pending sensitive action confirmation
        if (sessionState.getPendingSensitiveAction() != null) {
            return handlePendingConfirmation(cleanInput, targetLang, currentUser, sessionState);
        }

        // 2. Check if user is asking for a sensitive action
        String sensitiveIntent = detectSensitiveIntent(cleanInput);
        if (sensitiveIntent != null) {
            sessionState.setPendingSensitiveAction(sensitiveIntent);
            String confirmPrompt = "To protect your account, please confirm: do you want me to "
                    + describeSensitiveAction(sensitiveIntent) + "? Reply 'Yes' or 'Confirm' to proceed, or 'Cancel' to stop.";
            String localizedConfirm = localizeIfAiAvailable(confirmPrompt, targetLang);
            recordTurn(currentUser, sessionState, "ASSISTANT", localizedConfirm, targetLang.getBcp47Code(), null);
            return new VoiceReply(localizedConfirm, targetLang.getBcp47Code(), null, false);
        }

        // 3. Check deterministic voice navigation commands first
        String navRoute = detectNavigationRoute(cleanInput);

        // 4. Retrieve grounding context from FarmCare DB + Plant Doctor scan
        String dbContext = buildFarmCareKnowledgeContext(cleanInput, sessionState.getActiveScanContext());

        String replyText;
        String finalRoute = navRoute;

        if (aiClient.isAiConfigured()) {
            VoiceAiJson aiResult = callAgriVoiceAi(cleanInput, targetLang, dbContext, sessionState);
            replyText = aiResult.reply();
            if (finalRoute == null && aiResult.route() != null && !aiResult.route().isBlank()) {
                finalRoute = aiResult.route();
            }
        } else {
            replyText = buildDatabaseFallbackReply(cleanInput, navRoute, dbContext, targetLang, sessionState);
        }

        recordTurn(currentUser, sessionState, "ASSISTANT", replyText, targetLang.getBcp47Code(), finalRoute);
        return new VoiceReply(replyText, targetLang.getBcp47Code(), finalRoute, false);
    }

    @Override
    public List<VoiceConversationMessage> loadPersistedHistory(UserAccount user) {
        if (user == null) {
            return List.of();
        }
        return conversationRepository.findTop40ByUserEmailIgnoreCaseOrderByCreatedAtAsc(user.getEmail());
    }

    @Override
    @Transactional
    public void clearConversation(UserAccount user, AgriVoiceSessionState sessionState) {
        sessionState.clearTurns();
        if (user != null) {
            conversationRepository.deleteByUserEmailIgnoreCase(user.getEmail());
        }
    }

    private VoiceReply handlePendingConfirmation(String input, SupportedLanguage lang,
                                                 UserAccount user, AgriVoiceSessionState state) {
        String lower = input.toLowerCase(Locale.ROOT);
        String pending = state.getPendingSensitiveAction();
        state.setPendingSensitiveAction(null);

        if (lower.contains("yes") || lower.contains("confirm") || lower.contains("ok") || lower.contains("proceed")) {
            if ("CLEAR_HISTORY".equals(pending)) {
                clearConversation(user, state);
                String msg = localizeIfAiAvailable("Confirmed. Your AgriVoice conversation history has been cleared.", lang);
                return new VoiceReply(msg, lang.getBcp47Code(), null, true);
            }
            if ("LOGOUT".equals(pending)) {
                String msg = localizeIfAiAvailable("Confirmed. Logging you out safely now.", lang);
                return new VoiceReply(msg, lang.getBcp47Code(), "ACTION:LOGOUT", true);
            }
            String msg = localizeIfAiAvailable("For security, account changes or deletions must be completed directly in your Farmer Profile.", lang);
            recordTurn(user, state, "ASSISTANT", msg, lang.getBcp47Code(), "profile");
            return new VoiceReply(msg, lang.getBcp47Code(), "profile", true);
        }

        String cancelled = localizeIfAiAvailable("Cancelled. No changes were made to your account or data.", lang);
        recordTurn(user, state, "ASSISTANT", cancelled, lang.getBcp47Code(), null);
        return new VoiceReply(cancelled, lang.getBcp47Code(), null, false);
    }

    private String detectSensitiveIntent(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        if (lower.contains("clear conversation") || lower.contains("clear history") || lower.contains("delete chat")) {
            return "CLEAR_HISTORY";
        }
        if (lower.contains("logout") || lower.contains("log out") || lower.contains("sign out")) {
            return "LOGOUT";
        }
        if (lower.contains("delete account") || lower.contains("delete profile") || lower.contains("change password")) {
            return "PROFILE_CHANGE";
        }
        return null;
    }

    private String describeSensitiveAction(String action) {
        return switch (action) {
            case "CLEAR_HISTORY" -> "clear your AgriVoice conversation history";
            case "LOGOUT" -> "log out of your FarmCare session";
            default -> "open your Farmer Profile to modify sensitive account data";
        };
    }

    private String detectNavigationRoute(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        boolean wantsNav = lower.contains("open") || lower.contains("show") || lower.contains("go to")
                || lower.contains("navigate") || lower.contains("find") || lower.contains("take me");

        if (!wantsNav) {
            return null;
        }
        if (lower.contains("plant doctor") || lower.contains("scan") || lower.contains("camera")) {
            return "plant-doctor";
        }
        if (lower.contains("organic")) {
            return "organic";
        }
        if (lower.contains("pest")) {
            Optional<Crop> matchedCrop = cropService.findAll().stream()
                    .filter(c -> lower.contains(c.getName().toLowerCase(Locale.ROOT)))
                    .findFirst();
            if (matchedCrop.isPresent()) {
                return "pests?crop=" + URLEncoder.encode(matchedCrop.get().getName(), StandardCharsets.UTF_8);
            }
            return "pests";
        }
        if (lower.contains("advisory") || lower.contains("pesticide") || lower.contains("safety")) {
            return "advisory";
        }
        if (lower.contains("crop")) {
            return "crops";
        }
        if (lower.contains("awareness") || lower.contains("article")) {
            return "awareness";
        }
        if (lower.contains("profile") || lower.contains("account")) {
            return "profile";
        }
        if (lower.contains("dashboard") || lower.contains("home")) {
            return "dashboard";
        }
        return null;
    }

    private String buildFarmCareKnowledgeContext(String query, PlantScanRecord activeScan) {
        String lower = query.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder();

        if (activeScan != null) {
            sb.append("ACTIVE AI PLANT DOCTOR SCAN CONTEXT:\n")
              .append("- Detected Crop: ").append(activeScan.getDetectedCrop()).append("\n")
              .append("- Health Status: ").append(activeScan.getHealthStatus()).append("\n")
              .append("- Suspected Issue: ").append(activeScan.getSuspectedCondition()).append("\n")
              .append("- Symptoms: ").append(activeScan.getSymptomsDetected()).append("\n")
              .append("- Possible Causes: ").append(activeScan.getPossibleCauses()).append("\n")
              .append("- Severity: ").append(activeScan.getSeverityAssessment()).append("\n")
              .append("- Preventive Measures: ").append(activeScan.getPreventiveMeasures()).append("\n")
              .append("- Organic Options: ").append(activeScan.getOrganicTreatmentOptions()).append("\n")
              .append("- Soil/Crop Advice: ").append(activeScan.getSoilAndCropSuggestions()).append("\n")
              .append("- Chemical Safety Note: ").append(activeScan.getChemicalSafetyNote()).append("\n\n");
        }

        List<Crop> crops = cropService.findAll().stream()
                .filter(c -> lower.contains(c.getName().toLowerCase(Locale.ROOT))
                        || (activeScan != null && activeScan.getDetectedCrop() != null
                        && activeScan.getDetectedCrop().toLowerCase(Locale.ROOT).contains(c.getName().toLowerCase(Locale.ROOT))))
                .limit(3).toList();
        if (!crops.isEmpty()) {
            sb.append("FARMCARE CROPS DATABASE:\n");
            for (Crop c : crops) {
                sb.append("- ").append(c.getName()).append(" (").append(c.getCategory()).append("): ")
                  .append(c.getDescription()).append(" | Season: ").append(c.getGrowingSeason())
                  .append(" | Guide: ").append(c.getGrowingGuide()).append("\n");
            }
        }

        List<Pest> pests = pestService.findAll().stream()
                .filter(p -> lower.contains(p.getName().toLowerCase(Locale.ROOT))
                        || lower.contains(p.getAffectedCrop().getName().toLowerCase(Locale.ROOT))
                        || lower.contains("pest") || lower.contains("yellow"))
                .limit(4).toList();
        if (!pests.isEmpty()) {
            sb.append("FARMCARE PESTS DATABASE:\n");
            for (Pest p : pests) {
                sb.append("- ").append(p.getName()).append(" on ").append(p.getAffectedCrop().getName())
                  .append(" | Symptoms: ").append(p.getSymptoms())
                  .append(" | Prevention: ").append(p.getPreventionMethods()).append("\n");
            }
        }

        List<PesticideAdvisory> advisories = advisoryService.findAll().stream()
                .filter(a -> lower.contains(a.getCrop().getName().toLowerCase(Locale.ROOT))
                        || lower.contains(a.getPest().getName().toLowerCase(Locale.ROOT))
                        || lower.contains("pesticide") || lower.contains("spray"))
                .limit(3).toList();
        if (!advisories.isEmpty()) {
            sb.append("FARMCARE PESTICIDE ADVISORIES:\n");
            for (PesticideAdvisory a : advisories) {
                sb.append("- ").append(a.getCrop().getName()).append(" / ").append(a.getPest().getName())
                  .append(" [").append(a.getDataStatusLabel()).append("] | Safety: ").append(a.getSafetyPrecautions())
                  .append(" | PPE: ").append(a.getProtectiveEquipment())
                  .append(" | Waiting Period: ").append(a.getWaitingPeriodInfo()).append("\n");
            }
        }

        List<OrganicSolution> organics = organicService.findAll().stream()
                .filter(o -> lower.contains("organic") || lower.contains("neem") || lower.contains("compost")
                        || lower.contains("soil") || lower.contains("natural") || lower.contains("treat")
                        || activeScan != null)
                .limit(4).toList();
        if (!organics.isEmpty()) {
            sb.append("FARMCARE ORGANIC SOLUTIONS:\n");
            for (OrganicSolution o : organics) {
                sb.append("- ").append(o.getTitle()).append(" (").append(o.getCategory()).append("): ")
                  .append(o.getSummary()).append(" | Steps: ").append(o.getImplementationSteps()).append("\n");
            }
        }

        List<AwarenessArticle> articles = articleService.findAll().stream()
                .filter(ar -> lower.contains("soil") || lower.contains("water") || lower.contains("season")
                        || lower.contains("fertil") || lower.contains("sustain") || lower.contains("protect"))
                .limit(2).toList();
        if (!articles.isEmpty()) {
            sb.append("FARMCARE AWARENESS ARTICLES:\n");
            for (AwarenessArticle ar : articles) {
                sb.append("- ").append(ar.getTitle()).append(" (").append(ar.getCategory()).append("): ")
                  .append(ar.getSummary()).append("\n");
            }
        }

        return sb.toString();
    }

    private record VoiceAiJson(String reply, String route) {}

    private VoiceAiJson callAgriVoiceAi(String userMessage, SupportedLanguage targetLang,
                                         String dbContext, AgriVoiceSessionState state) {
        String history = state.getSessionTurns().stream()
                .skip(Math.max(0, state.getSessionTurns().size() - 8L))
                .map(t -> t.sender() + ": " + t.text())
                .collect(Collectors.joining("\n"));

        String systemPrompt = """
                You are AgriVoice, FarmCare's multilingual AI farming voice assistant.
                Respond in %s (%s). Use clear, farmer-friendly, natural spoken sentences (no markdown asterisks).
                Return ONLY valid JSON:
                {"reply": "your spoken/written answer in the target language", "navigationRoute": null or one of "dashboard"|"crops"|"pests"|"advisory"|"organic"|"awareness"|"profile"|"plant-doctor"}

                STRICT SAFETY & RELIABILITY RULES:
                1. Ground answers primarily in the provided FarmCare Database and AI Plant Doctor Scan Context.
                2. Distinguish suspected/possible plant issues from confirmed diagnoses; recommend agricultural expert verification when uncertain.
                3. NEVER invent commercial pesticide names, chemical dosages, or spray mixing ratios. Always remind farmers to follow verified product labels.
                4. If the question is unrelated to farming, agriculture, crops, pests, soil, water, or FarmCare navigation, politely explain in the target language that AgriVoice specializes in farming.
                """.formatted(targetLang.getEnglishName(), targetLang.getBcp47Code());

        String userPrompt = "TARGET LANGUAGE: " + targetLang.getDisplayName() + "\n\n"
                + "RECENT CONVERSATION:\n" + history + "\n\n"
                + "FARMCARE KNOWLEDGE CONTEXT:\n" + (dbContext.isBlank() ? "No direct DB keyword hit." : dbContext) + "\n\n"
                + "FARMER MESSAGE: " + userMessage;

        JsonNode json = aiClient.generateMultimodalJson(systemPrompt, userPrompt, null, null);
        String reply = json.path("reply").asText("I am here to help with your farming questions.");
        String route = json.path("navigationRoute").isNull() ? null : json.path("navigationRoute").asText(null);
        return new VoiceAiJson(reply, route);
    }

    private String buildDatabaseFallbackReply(String query, String navRoute, String dbContext,
                                              SupportedLanguage lang, AgriVoiceSessionState state) {
        if (navRoute != null) {
            return "Navigating you to the requested FarmCare section now. " +
                    "(Note: Set FARMCARE_AI_API_KEY on the server to enable full multilingual AI conversation.)";
        }
        if (state.getActiveScanContext() != null && (query.toLowerCase(Locale.ROOT).contains("plant")
                || query.toLowerCase(Locale.ROOT).contains("wrong") || query.toLowerCase(Locale.ROOT).contains("treat")
                || query.toLowerCase(Locale.ROOT).contains("organic"))) {
            PlantScanRecord s = state.getActiveScanContext();
            return "Based on your recent Plant Doctor scan (" + s.getDetectedCrop() + " — " + s.getSuspectedCondition() + "): "
                    + s.getOrganicTreatmentOptions() + " Preventive care: " + s.getPreventiveMeasures()
                    + " (For full AI answers in " + lang.getEnglishName() + ", configure FARMCARE_AI_API_KEY on the server.)";
        }
        if (!dbContext.isBlank()) {
            String compact = dbContext.length() > 550 ? dbContext.substring(0, 550) + "..." : dbContext;
            return "Here is what I found in the FarmCare database:\n" + compact
                    + "\n\n(Configure FARMCARE_AI_API_KEY on the server for full conversational AI in " + lang.getEnglishName() + ".)";
        }
        return "Namaste! AgriVoice requires the server environment variable FARMCARE_AI_API_KEY for live multilingual AI answers. "
                + "Meanwhile, you can use voice navigation like 'Open crop information', 'Show organic solutions', or 'Open pesticide advisory'.";
    }

    private String localizeIfAiAvailable(String englishText, SupportedLanguage lang) {
        if (lang == SupportedLanguage.ENGLISH || !aiClient.isAiConfigured()) {
            return englishText;
        }
        try {
            return aiClient.generateText(
                    "Translate accurately into " + lang.getEnglishName() + ". Return only the translated sentence.",
                    englishText
            );
        } catch (Exception ex) {
            return englishText;
        }
    }

    private void recordTurn(UserAccount user, AgriVoiceSessionState state, String sender,
                            String text, String langCode, String navRoute) {
        state.addTurn(sender, text, langCode, navRoute);
        if (user != null) {
            VoiceConversationMessage msg = new VoiceConversationMessage();
            msg.setUserEmail(user.getEmail());
            msg.setSender(sender);
            msg.setLanguageCode(langCode);
            msg.setMessageText(text);
            msg.setNavigationRoute(navRoute);
            msg.setCreatedAt(LocalDateTime.now());
            conversationRepository.save(msg);
        }
    }
}
