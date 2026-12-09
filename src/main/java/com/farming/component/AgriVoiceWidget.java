package com.farming.component;

import com.farming.entity.PlantScanRecord;
import com.farming.entity.UserAccount;
import com.farming.entity.VoiceConversationMessage;
import com.farming.security.SecurityService;
import com.farming.service.*;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.QueryParameters;

import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Floating "Ask AgriVoice" multilingual AI farming voice assistant present across all FarmCare pages.
 */
@JsModule("./js/farmcare-media.js")
public class AgriVoiceWidget extends Div {

    private static final String WELCOME_MESSAGE =
            "Namaste! Welcome to FarmCare. I am your personal farming assistant. " +
            "Ask me anything about crops, pests, organic farming or pesticide safety.";

    private static final List<String> SUGGESTED_QUESTIONS = List.of(
            "How can I protect my tomato plants?",
            "What are organic alternatives to chemical pesticides?",
            "How do I identify common crop diseases?",
            "How can I improve soil fertility?",
            "What should I do if my crop leaves turn yellow?",
            "How can I control pests naturally?"
    );

    private final AgriVoiceService voiceService;
    private final SpeechService speechService;
    private final SecurityService securityService;
    private final AgriVoiceSessionState sessionState;

    private final Div panel = new Div();
    private final Div messagesContainer = new Div();
    private final Div suggestionsWrap = new Div();
    private final Div scanContextBanner = new Div();
    private final Div waveformBox = new Div();
    private final Span transcriptPreview = new Span();
    private final ComboBox<SupportedLanguage> languageSelector = new ComboBox<>();
    private final Checkbox autoDetectCheck = new Checkbox("Auto-detect speech");
    private final TextField inputField = new TextField();

    private final Button bigMicBtn = new Button(VaadinIcon.MICROPHONE.create());
    private final Button startSpeakBtn = new Button("Start Speaking", VaadinIcon.MICROPHONE.create());
    private final Button stopSpeakBtn = new Button("Stop Recording", VaadinIcon.STOP.create());
    private final Button speakerBtn = new Button("Listen", VaadinIcon.VOLUME_UP.create());
    private final Button pauseBtn = new Button(VaadinIcon.PAUSE.create());
    private final Button resumeBtn = new Button(VaadinIcon.PLAY.create());
    private final Button stopAudioBtn = new Button(VaadinIcon.STOP.create());
    private final Button replayBtn = new Button("Replay", VaadinIcon.REFRESH.create());

    private String lastAssistantText = WELCOME_MESSAGE;
    private String lastAssistantLang = "en-IN";
    private boolean recording = false;

    public AgriVoiceWidget(AgriVoiceService voiceService,
                           SpeechService speechService,
                           SecurityService securityService,
                           AgriVoiceSessionState sessionState) {
        this.voiceService = voiceService;
        this.speechService = speechService;
        this.securityService = securityService;
        this.sessionState = sessionState;

        buildFloatingButton();
        buildAssistantPanel();
        add(panel);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        syncPersistedHistoryIfNeeded();
        refreshScanContextBanner();
        renderMessages();
        if (sessionState.isOpenOnNextAttach()) {
            sessionState.setOpenOnNextAttach(false);
            panel.setVisible(true);
        }
    }

    public void openWithScanContext(PlantScanRecord scan) {
        sessionState.setActiveScanContext(scan);
        refreshScanContextBanner();
        panel.setVisible(true);
        if (scan != null) {
            inputField.setPlaceholder("Ask about " + scan.getDetectedCrop() + " (" + scan.getSuspectedCondition() + ")...");
        }
    }

    private void buildFloatingButton() {
        Button fab = new Button("Ask AgriVoice", VaadinIcon.MICROPHONE.create(), e -> {
            boolean next = !panel.isVisible();
            panel.setVisible(next);
            if (next) {
                refreshScanContextBanner();
                renderMessages();
            }
        });
        fab.addClassName("fc-agrivoice-fab");
        fab.getElement().setAttribute("aria-label", "Ask AgriVoice AI Farming Assistant");
        add(fab);
    }

    private void buildAssistantPanel() {
        panel.addClassName("fc-agrivoice-panel");
        panel.setVisible(false);

        // Header
        Div header = new Div();
        header.addClassName("fc-agrivoice-header");

        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        Icon micIcon = VaadinIcon.MICROPHONE.create();
        micIcon.setSize("20px");
        VerticalLayout titleStack = new VerticalLayout();
        titleStack.setPadding(false);
        titleStack.setSpacing(false);
        Span name = new Span("AgriVoice");
        name.getStyle().set("font-weight", "800").set("font-size", "1.05rem");
        Span sub = new Span("Multilingual AI Farming Assistant");
        sub.getStyle().set("font-size", "0.76rem").set("opacity", "0.9");
        titleStack.add(name, sub);
        titleRow.add(micIcon, titleStack);

        HorizontalLayout headerActions = new HorizontalLayout();
        headerActions.setSpacing(false);
        Button clearBtn = new Button(VaadinIcon.TRASH.create(), e -> handleClearConversation());
        clearBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        clearBtn.getStyle().set("color", "#FFFFFF");
        clearBtn.getElement().setAttribute("title", "Clear Conversation");

        Button closeBtn = new Button(VaadinIcon.CLOSE.create(), e -> {
            stopRecordingIfActive();
            getElement().executeJs("window.farmcareMedia.stopAudio($0)", getElement());
            panel.setVisible(false);
        });
        closeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        closeBtn.getStyle().set("color", "#FFFFFF");
        headerActions.add(clearBtn, closeBtn);

        header.add(titleRow, headerActions);

        // Language Bar
        Div langBar = new Div();
        langBar.getStyle()
                .set("padding", "0.6rem 0.9rem")
                .set("background", "#FFFFFF")
                .set("border-bottom", "1px solid #DCE7DF")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "space-between")
                .set("gap", "0.5rem")
                .set("flex-wrap", "wrap");

        languageSelector.setItems(SupportedLanguage.values());
        languageSelector.setItemLabelGenerator(SupportedLanguage::getDisplayName);
        languageSelector.setValue(SupportedLanguage.fromCode(sessionState.getSelectedLanguage()));
        languageSelector.setWidth("195px");
        languageSelector.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                sessionState.setSelectedLanguage(e.getValue().getBcp47Code());
                lastAssistantLang = e.getValue().getBcp47Code();
            }
        });

        autoDetectCheck.setValue(sessionState.isAutoDetectLanguage());
        autoDetectCheck.addValueChangeListener(e -> sessionState.setAutoDetectLanguage(Boolean.TRUE.equals(e.getValue())));
        autoDetectCheck.getStyle().set("font-size", "0.8rem");

        langBar.add(languageSelector, autoDetectCheck);

        // Scan Context Banner
        scanContextBanner.getStyle()
                .set("background", "#E8F5E9")
                .set("border-bottom", "1px solid #C8E6C9")
                .set("padding", "0.45rem 0.9rem")
                .set("font-size", "0.8rem")
                .set("color", "#1B5E36")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "space-between");
        scanContextBanner.setVisible(false);

        // Messages Container
        messagesContainer.addClassName("fc-agrivoice-messages");

        // Suggested Questions
        suggestionsWrap.getStyle()
                .set("padding", "0.5rem 0.85rem")
                .set("background", "#FFFFFF")
                .set("border-top", "1px solid #EEF3EF")
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("gap", "0.35rem");
        for (String q : SUGGESTED_QUESTIONS) {
            Button chip = new Button(q, e -> sendUserText(q));
            chip.addThemeVariants(ButtonVariant.LUMO_SMALL);
            chip.getStyle()
                    .set("background", "#E8F5E9")
                    .set("color", "#1B5E36")
                    .set("border-radius", "999px")
                    .set("font-size", "0.75rem");
            suggestionsWrap.add(chip);
        }

        // Voice Controls & Waveform
        Div voiceControls = buildVoiceControlsArea();

        // Text Input Fallback
        Div inputRow = new Div();
        inputRow.getStyle()
                .set("padding", "0.6rem 0.85rem 0.8rem 0.85rem")
                .set("background", "#FFFFFF")
                .set("display", "flex")
                .set("align-items", "center")
                .set("gap", "0.5rem");

        inputField.setPlaceholder("Type a farming question or voice command...");
        inputField.getStyle().set("flex", "1");
        inputField.addKeyPressListener(Key.ENTER, e -> sendTypedInput());

        Button sendBtn = new Button("Send", VaadinIcon.ARROW_RIGHT.create(), e -> sendTypedInput());
        sendBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        sendBtn.addClassName("fc-btn-primary");

        inputRow.add(inputField, sendBtn);

        panel.add(header, langBar, scanContextBanner, messagesContainer, suggestionsWrap, voiceControls, inputRow);
    }

    private Div buildVoiceControlsArea() {
        Div box = new Div();
        box.getStyle()
                .set("padding", "0.65rem 0.85rem")
                .set("background", "#FFFFFF")
                .set("border-top", "1px solid #DCE7DF")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "0.5rem");

        // Waveform & Live Transcript
        waveformBox.addClassName("fc-waveform");
        for (int i = 0; i < 10; i++) {
            Div bar = new Div();
            bar.addClassName("fc-wave-bar");
            waveformBox.add(bar);
        }
        waveformBox.setVisible(false);

        transcriptPreview.getStyle()
                .set("font-size", "0.82rem")
                .set("color", "#1B5E36")
                .set("font-style", "italic")
                .set("background", "#F7FAF7")
                .set("padding", "0.35rem 0.6rem")
                .set("border-radius", "8px");
        transcriptPreview.setVisible(false);

        // Big mic + Start/Stop
        bigMicBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        bigMicBtn.getStyle()
                .set("background", "#1B5E36")
                .set("color", "#FFFFFF")
                .set("border-radius", "999px")
                .set("width", "44px")
                .set("height", "44px");
        bigMicBtn.addClickListener(e -> {
            if (recording) {
                stopSpeaking();
            } else {
                startSpeaking();
            }
        });

        startSpeakBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        startSpeakBtn.addClassName("fc-btn-secondary");
        startSpeakBtn.addClickListener(e -> startSpeaking());

        stopSpeakBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        stopSpeakBtn.setEnabled(false);
        stopSpeakBtn.addClickListener(e -> stopSpeaking());

        HorizontalLayout micRow = new HorizontalLayout(bigMicBtn, startSpeakBtn, stopSpeakBtn, waveformBox);
        micRow.setWidthFull();
        micRow.setAlignItems(FlexComponent.Alignment.CENTER);
        micRow.getStyle().set("flex-wrap", "wrap").set("gap", "0.45rem");

        // Audio Playback Controls
        speakerBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        speakerBtn.addClassName("fc-btn-secondary");
        speakerBtn.addClickListener(e -> speakText(lastAssistantText, lastAssistantLang));

        pauseBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        pauseBtn.getElement().setAttribute("title", "Pause");
        pauseBtn.addClickListener(e -> getElement().executeJs("window.farmcareMedia.pauseAudio($0)", getElement()));

        resumeBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        resumeBtn.getElement().setAttribute("title", "Resume");
        resumeBtn.addClickListener(e -> getElement().executeJs("window.farmcareMedia.resumeAudio($0)", getElement()));

        stopAudioBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        stopAudioBtn.getElement().setAttribute("title", "Stop Audio");
        stopAudioBtn.addClickListener(e -> getElement().executeJs("window.farmcareMedia.stopAudio($0)", getElement()));

        replayBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        replayBtn.addClickListener(e -> getElement().executeJs("window.farmcareMedia.replayLastAudio($0)", getElement()));

        pauseBtn.setEnabled(false);
        resumeBtn.setEnabled(false);
        stopAudioBtn.setEnabled(false);

        HorizontalLayout audioRow = new HorizontalLayout(speakerBtn, pauseBtn, resumeBtn, stopAudioBtn, replayBtn);
        audioRow.setWidthFull();
        audioRow.setAlignItems(FlexComponent.Alignment.CENTER);
        audioRow.getStyle().set("flex-wrap", "wrap").set("gap", "0.25rem");

        box.add(transcriptPreview, micRow, audioRow);
        return box;
    }

    private void startSpeaking() {
        SupportedLanguage lang = languageSelector.getValue() != null ? languageSelector.getValue() : SupportedLanguage.ENGLISH;
        boolean autoDetect = Boolean.TRUE.equals(autoDetectCheck.getValue());
        transcriptPreview.setText("Requesting microphone permission...");
        transcriptPreview.setVisible(true);
        getElement().executeJs(
                "window.farmcareMedia.startRecording($0, $1, $2, $3)",
                getElement(), waveformBox.getElement(), lang.getBcp47Code(), autoDetect
        );
    }

    private void stopSpeaking() {
        stopRecordingIfActive();
    }

    private void stopRecordingIfActive() {
        if (recording) {
            getElement().executeJs("window.farmcareMedia.stopRecording()");
        }
    }

    @ClientCallable
    public void onRecordingStarted() {
        recording = true;
        bigMicBtn.addClassName("fc-mic-pulse");
        startSpeakBtn.setEnabled(false);
        stopSpeakBtn.setEnabled(true);
        waveformBox.setVisible(true);
        transcriptPreview.setText("Listening... Speak your farming question.");
        transcriptPreview.setVisible(true);
    }

    @ClientCallable
    public void onInterimTranscript(String interim) {
        if (interim != null && !interim.isBlank()) {
            transcriptPreview.setText("Heard: \"" + interim + "\"");
            transcriptPreview.setVisible(true);
        }
    }

    @ClientCallable
    public void onMicError(String errorMsg) {
        recording = false;
        resetRecordingUi();
        transcriptPreview.setText(errorMsg);
        transcriptPreview.setVisible(true);
    }

    @ClientCallable
    public void onRecordingComplete(String base64Audio, String mimeType, String browserFallbackTranscript) {
        recording = false;
        resetRecordingUi();

        SupportedLanguage selected = languageSelector.getValue() != null
                ? languageSelector.getValue() : SupportedLanguage.ENGLISH;
        boolean autoDetect = Boolean.TRUE.equals(autoDetectCheck.getValue());

        String finalTranscript = "";
        String effectiveLang = selected.getBcp47Code();

        if (base64Audio != null && !base64Audio.isBlank()) {
            try {
                byte[] audioBytes = Base64.getDecoder().decode(base64Audio);
                SpeechService.TranscriptionResult stt = speechService.transcribeAudio(
                        audioBytes, mimeType, selected.getBcp47Code(), autoDetect);
                if (stt.available() && !stt.transcript().isBlank()) {
                    finalTranscript = stt.transcript();
                    if (autoDetect && stt.detectedLanguageCode() != null) {
                        SupportedLanguage detected = SupportedLanguage.fromCode(stt.detectedLanguageCode());
                        languageSelector.setValue(detected);
                        effectiveLang = detected.getBcp47Code();
                    }
                }
            } catch (Exception ignored) {
                // Fall back to browser transcript if available
            }
        }

        if (finalTranscript.isBlank() && browserFallbackTranscript != null && !browserFallbackTranscript.isBlank()) {
            finalTranscript = browserFallbackTranscript;
        }

        if (finalTranscript.isBlank()) {
            transcriptPreview.setText("No clear speech recognized. Please try speaking again or type your question below.");
            transcriptPreview.setVisible(true);
            return;
        }

        transcriptPreview.setText("Recognized (" + SupportedLanguage.fromCode(effectiveLang).getEnglishName() + "): \"" + finalTranscript + "\"");
        transcriptPreview.setVisible(true);
        sendUserText(finalTranscript);
    }

    @ClientCallable
    public void onPlaybackStateChanged(String state) {
        boolean playing = "PLAYING".equals(state);
        boolean paused = "PAUSED".equals(state);
        pauseBtn.setEnabled(playing);
        resumeBtn.setEnabled(paused);
        stopAudioBtn.setEnabled(playing || paused);
    }

    private void resetRecordingUi() {
        bigMicBtn.removeClassName("fc-mic-pulse");
        startSpeakBtn.setEnabled(true);
        stopSpeakBtn.setEnabled(false);
        waveformBox.setVisible(false);
    }

    private void sendTypedInput() {
        String text = inputField.getValue();
        if (text == null || text.isBlank()) {
            return;
        }
        inputField.clear();
        sendUserText(text.trim());
    }

    private void sendUserText(String text) {
        UserAccount user = securityService.getCurrentAccount().orElse(null);
        String langCode = languageSelector.getValue() != null
                ? languageSelector.getValue().getBcp47Code() : SupportedLanguage.ENGLISH.getBcp47Code();

        AgriVoiceService.VoiceReply reply = voiceService.handleMessage(text, langCode, user, sessionState);
        lastAssistantText = reply.replyText();
        lastAssistantLang = reply.languageCode();

        renderMessages();
        speakText(reply.replyText(), reply.languageCode());

        if (reply.navigationTarget() != null && !reply.navigationTarget().isBlank()) {
            handleNavigationTarget(reply.navigationTarget());
        }
    }

    private void handleNavigationTarget(String target) {
        if ("ACTION:LOGOUT".equals(target)) {
            securityService.logout();
            return;
        }
        if (target.contains("?")) {
            String[] parts = target.split("\\?", 2);
            String route = parts[0];
            String[] kv = parts[1].split("=", 2);
            if (kv.length == 2) {
                UI.getCurrent().navigate(route, QueryParameters.simple(Map.of(kv[0], kv[1])));
                return;
            }
        }
        UI.getCurrent().navigate(target);
    }

    private void speakText(String text, String langCode) {
        if (text == null || text.isBlank()) {
            return;
        }
        SpeechService.SynthesisResult tts = speechService.synthesizeSpeech(text, langCode);
        if (tts.backendAudioAvailable() && tts.audioBytes().length > 0) {
            String base64 = Base64.getEncoder().encodeToString(tts.audioBytes());
            getElement().executeJs(
                    "window.farmcareMedia.playAudioBase64($0, $1, $2, $3, $4)",
                    base64, tts.mimeType(), text, langCode, getElement()
            );
        } else {
            getElement().executeJs(
                    "window.farmcareMedia.speakBrowserTts($0, $1, $2)",
                    text, langCode, getElement()
            );
        }
    }

    private void syncPersistedHistoryIfNeeded() {
        if (!sessionState.getSessionTurns().isEmpty()) {
            return;
        }
        securityService.getCurrentAccount().ifPresent(user -> {
            List<VoiceConversationMessage> saved = voiceService.loadPersistedHistory(user);
            for (VoiceConversationMessage msg : saved) {
                sessionState.addTurn(msg.getSender(), msg.getMessageText(), msg.getLanguageCode(), msg.getNavigationRoute());
            }
        });
    }

    private void refreshScanContextBanner() {
        PlantScanRecord scan = sessionState.getActiveScanContext();
        if (scan == null) {
            scanContextBanner.setVisible(false);
            scanContextBanner.removeAll();
            return;
        }
        scanContextBanner.removeAll();
        Span label = new Span("Plant Scan Context: " + scan.getDetectedCrop() + " — " + scan.getSuspectedCondition());
        Button clearCtx = new Button("Clear", e -> {
            sessionState.setActiveScanContext(null);
            refreshScanContextBanner();
        });
        clearCtx.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        clearCtx.getStyle().set("color", "#1B5E36").set("font-size", "0.78rem");
        scanContextBanner.add(label, clearCtx);
        scanContextBanner.setVisible(true);
    }

    private void renderMessages() {
        messagesContainer.removeAll();
        addBubble("ASSISTANT", WELCOME_MESSAGE);
        for (AgriVoiceSessionState.ChatTurn turn : sessionState.getSessionTurns()) {
            addBubble(turn.sender(), turn.text());
        }
        messagesContainer.getElement().executeJs("this.scrollTop = this.scrollHeight;");
    }

    private void addBubble(String sender, String text) {
        Div bubble = new Div();
        bubble.addClassName("USER".equals(sender) ? "fc-chat-bubble-user" : "fc-chat-bubble-bot");
        bubble.setText(text);
        messagesContainer.add(bubble);
    }

    private void handleClearConversation() {
        UserAccount user = securityService.getCurrentAccount().orElse(null);
        voiceService.clearConversation(user, sessionState);
        transcriptPreview.setVisible(false);
        lastAssistantText = WELCOME_MESSAGE;
        renderMessages();
        Notification.show("Conversation cleared.", 2000, Notification.Position.TOP_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
}
