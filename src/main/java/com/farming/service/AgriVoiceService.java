package com.farming.service;

import com.farming.entity.UserAccount;
import com.farming.entity.VoiceConversationMessage;

import java.util.List;

public interface AgriVoiceService {

    record VoiceReply(String replyText, String languageCode, String navigationTarget, boolean executedSensitiveAction) {}

    VoiceReply handleMessage(String userMessage, String requestedLanguageCode, UserAccount currentUser, AgriVoiceSessionState sessionState);

    List<VoiceConversationMessage> loadPersistedHistory(UserAccount user);

    void clearConversation(UserAccount user, AgriVoiceSessionState sessionState);
}
