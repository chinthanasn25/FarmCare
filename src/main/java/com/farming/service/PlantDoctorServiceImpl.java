package com.farming.service;

import com.farming.entity.*;
import com.farming.repository.PlantScanRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Integrates secure backend AI vision analysis with FarmCare's verified pesticide advisory
 * and organic farming database. Never fabricates diagnoses or unverified chemical dosages.
 */
@Service
public class PlantDoctorServiceImpl implements PlantDoctorService {

    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private static final String SYSTEM_PROMPT = """
            You are FarmCare AI Plant Doctor, a cautious agronomic visual inspection assistant.
            Analyze the provided crop, leaf, fruit, or plant photograph and return ONLY valid JSON with these exact keys:
            {
              "imageClear": true/false,
              "detectedCrop": "string (e.g., Tomato (suspected) or Unknown)",
              "healthStatus": "Healthy | Potentially Affected | Unclear Image",
              "suspectedCondition": "string (possible disease, pest damage, nutrient deficiency, or No obvious disease/pest seen)",
              "confidencePercent": integer 0-100 ONLY if genuinely assessable, otherwise null,
              "symptomsDetected": "string explaining visible leaf/stem/fruit symptoms",
              "possibleCauses": "string explaining biological, environmental, or nutritional possibilities",
              "severityAssessment": "string stating mild/moderate/high or indeterminate with explicit uncertainty",
              "preventiveMeasures": "string with cultural and preventive farming steps",
              "organicTreatmentOptions": "string with safe natural/organic/IPM management options",
              "soilAndCropSuggestions": "string with soil health, spacing, and irrigation practices",
              "matchedOrganicCategory": "one of: Neem-based pest management | Composting | Crop rotation | Intercropping | Biological pest control | Natural pest prevention | Soil health management",
              "trustedReferenceLinks": "newline-separated authoritative agricultural URLs (e.g., https://icar.org.in, https://agritech.tnau.ac.in, https://www.fao.org)"
            }
            CRITICAL SAFETY RULES:
            - Never claim an uncertain visual inspection is a confirmed laboratory diagnosis.
            - If blurry, dark, or not a plant/crop image, set imageClear=false and request a clearer photo.
            - Never invent commercial pesticide brand names, chemical dosages, or spray ratios.
            """;

    private final AiGatewayClient aiClient;
    private final PlantScanRepository scanRepository;
    private final AdvisoryService advisoryService;
    private final OrganicSolutionService organicService;

    public PlantDoctorServiceImpl(AiGatewayClient aiClient,
                                  PlantScanRepository scanRepository,
                                  AdvisoryService advisoryService,
                                  OrganicSolutionService organicService) {
        this.aiClient = aiClient;
        this.scanRepository = scanRepository;
        this.advisoryService = advisoryService;
        this.organicService = organicService;
    }

    @Override
    public boolean isAiConfigured() {
        return aiClient.isAiConfigured();
    }

    @Override
    @Transactional
    public PlantScanRecord analyzeImage(byte[] imageBytes, String mimeType, UserAccount currentUser) {
        validateImage(imageBytes, mimeType);
        String normalizedMime = "image/jpg".equalsIgnoreCase(mimeType) ? "image/jpeg" : mimeType.toLowerCase();

        String locationHint = currentUser != null && currentUser.getState() != null && !currentUser.getState().isBlank()
                ? "Farmer region context: " + currentUser.getLocation() + ", " + currentUser.getState() + "."
                : "No specific farmer location provided.";

        JsonNode json = aiClient.generateMultimodalJson(
                SYSTEM_PROMPT,
                "Inspect this plant photograph carefully for crop identity, disease, pest damage, or nutrient deficiency. " + locationHint,
                imageBytes,
                normalizedMime
        );

        PlantScanRecord record = new PlantScanRecord();
        record.setUser(currentUser);
        record.setImageBytes(imageBytes);
        record.setMimeType(normalizedMime);
        record.setImageClear(json.path("imageClear").asBoolean(true));
        record.setDetectedCrop(textOrDefault(json, "detectedCrop", "Uncertain crop"));
        record.setHealthStatus(textOrDefault(json, "healthStatus", "Uncertain"));
        record.setSuspectedCondition(textOrDefault(json, "suspectedCondition", "Requires closer inspection"));

        JsonNode confNode = json.path("confidencePercent");
        if (!confNode.isMissingNode() && !confNode.isNull() && confNode.isInt()) {
            int val = Math.max(0, Math.min(100, confNode.asInt()));
            record.setConfidencePercent(val);
        }

        record.setSymptomsDetected(textOrDefault(json, "symptomsDetected", "No specific visual symptoms extracted."));
        record.setPossibleCauses(textOrDefault(json, "possibleCauses", "Requires field scouting or expert verification."));
        record.setSeverityAssessment(textOrDefault(json, "severityAssessment", "Uncertain severity from photograph alone."));
        record.setPreventiveMeasures(textOrDefault(json, "preventiveMeasures", "Maintain crop spacing, field sanitation, and regular morning scouting."));
        record.setOrganicTreatmentOptions(textOrDefault(json, "organicTreatmentOptions", "Prioritize neem-based IPM, sticky traps, and biological control."));
        record.setSoilAndCropSuggestions(textOrDefault(json, "soilAndCropSuggestions", "Enrich soil with well-cured compost and avoid overhead evening watering."));
        record.setMatchedOrganicCategory(textOrDefault(json, "matchedOrganicCategory", "Natural pest prevention"));
        record.setTrustedReferenceLinks(textOrDefault(json, "trustedReferenceLinks",
                "https://icar.org.in\nhttps://agritech.tnau.ac.in\nhttps://www.fao.org/pest-and-pesticide-management"));
        record.setChemicalSafetyNote(buildVerifiedChemicalSafetyNote(record, currentUser));
        record.setCreatedAt(LocalDateTime.now());

        if (currentUser != null) {
            return scanRepository.save(record);
        }
        return record;
    }

    @Override
    @Transactional
    public PlantScanRecord saveToProfile(Long scanId, Long userId) {
        PlantScanRecord record = scanRepository.findById(scanId)
                .orElseThrow(() -> new IllegalArgumentException("Scan record not found."));
        if (record.getUser() == null || !record.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only save your own plant scan records.");
        }
        record.setSavedToProfile(true);
        return scanRepository.save(record);
    }

    @Override
    public List<PlantScanRecord> findHistoryForUser(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return scanRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<PlantScanRecord> findSavedForUser(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return scanRepository.findByUserIdAndSavedToProfileTrueOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional
    public void deleteScan(Long scanId, Long userId) {
        scanRepository.findById(scanId).ifPresent(scan -> {
            if (scan.getUser() != null && scan.getUser().getId().equals(userId)) {
                scanRepository.delete(scan);
            }
        });
    }

    @Override
    public List<OrganicSolution> findRelevantOrganicSolutions(PlantScanRecord scan) {
        if (scan == null) {
            return organicService.findAll();
        }
        List<OrganicSolution> byCategory = organicService.search("", scan.getMatchedOrganicCategory());
        if (!byCategory.isEmpty()) {
            return byCategory;
        }
        return organicService.findAll().stream().limit(3).toList();
    }

    private String buildVerifiedChemicalSafetyNote(PlantScanRecord record, UserAccount currentUser) {
        String crop = record.getDetectedCrop() != null ? record.getDetectedCrop().toLowerCase() : "";
        String cond = record.getSuspectedCondition() != null ? record.getSuspectedCondition().toLowerCase() : "";

        List<PesticideAdvisory> verifiedMatches = advisoryService.findAll().stream()
                .filter(PesticideAdvisory::isVerifiedRecord)
                .filter(adv -> crop.contains(adv.getCrop().getName().toLowerCase())
                        || cond.contains(adv.getPest().getName().toLowerCase()))
                .toList();

        if (verifiedMatches.isEmpty()) {
            String region = currentUser != null && currentUser.getState() != null && !currentUser.getState().isBlank()
                    ? " in " + currentUser.getState()
                    : "";
            return "No verified chemical pesticide recommendation exists in FarmCare for '" +
                    record.getDetectedCrop() + "' / '" + record.getSuspectedCondition() + "'" + region +
                    ". Do not apply unverified chemicals or guess dosages. Consult a local agricultural extension officer " +
                    "and follow only officially registered product labels.";
        }

        PesticideAdvisory match = verifiedMatches.get(0);
        return "Verified FarmCare Record (" + match.getCrop().getName() + " — " + match.getPest().getName() + "): "
                + match.getRegisteredProductInfo() + " | Label Instructions: " + match.getProductLabelInstructions()
                + " | PPE: " + match.getProtectiveEquipment() + " | Waiting Period: " + match.getWaitingPeriodInfo();
    }

    private void validateImage(byte[] imageBytes, String mimeType) {
        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalArgumentException("Please capture or upload a crop photograph before analyzing.");
        }
        if (imageBytes.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image file exceeds the 5 MB limit. Please upload a smaller image.");
        }
        if (mimeType == null || !ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase())) {
            throw new IllegalArgumentException("Unsupported image format. Please use JPG, JPEG, PNG, or WEBP.");
        }
    }

    private String textOrDefault(JsonNode node, String field, String fallback) {
        JsonNode child = node.path(field);
        if (child.isMissingNode() || child.isNull() || child.asText().isBlank()) {
            return fallback;
        }
        return child.asText().trim();
    }
}
