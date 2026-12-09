package com.farming.service;

import com.farming.entity.PlantScanRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds active AgriVoice session context across page navigations, including language,
 * chat messages, pending sensitive action confirmation, and active Plant Doctor scan.
 */
@Component
@SessionScope
public class AgriVoiceSessionState implements Serializable {

    public record ChatTurn(String sender, String text, String languageCode, String navigationRoute) implements Serializable {}

    private String selectedLanguage = "en-IN";
    private boolean autoDetectLanguage = true;
    private PlantScanRecord activeScanContext;
    private String pendingSensitiveAction;
    private boolean openOnNextAttach = false;
    private final List<ChatTurn> sessionTurns = new ArrayList<>();

    public String getSelectedLanguage() {
        return selectedLanguage;
    }

    public void setSelectedLanguage(String selectedLanguage) {
        this.selectedLanguage = selectedLanguage;
    }

    public boolean isAutoDetectLanguage() {
        return autoDetectLanguage;
    }

    public void setAutoDetectLanguage(boolean autoDetectLanguage) {
        this.autoDetectLanguage = autoDetectLanguage;
    }

    public PlantScanRecord getActiveScanContext() {
        return activeScanContext;
    }

    public void setActiveScanContext(PlantScanRecord activeScanContext) {
        this.activeScanContext = activeScanContext;
    }

    public String getPendingSensitiveAction() {
        return pendingSensitiveAction;
    }

    public void setPendingSensitiveAction(String pendingSensitiveAction) {
        this.pendingSensitiveAction = pendingSensitiveAction;
    }

    public boolean isOpenOnNextAttach() {
        return openOnNextAttach;
    }

    public void setOpenOnNextAttach(boolean openOnNextAttach) {
        this.openOnNextAttach = openOnNextAttach;
    }

    public List<ChatTurn> getSessionTurns() {
        return sessionTurns;
    }

    public void addTurn(String sender, String text, String languageCode, String navigationRoute) {
        sessionTurns.add(new ChatTurn(sender, text, languageCode, navigationRoute));
    }

    public void clearTurns() {
        sessionTurns.clear();
        pendingSensitiveAction = null;
    }
}
