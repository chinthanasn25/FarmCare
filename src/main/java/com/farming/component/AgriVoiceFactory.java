package com.farming.component;

import com.farming.security.SecurityService;
import com.farming.service.AgriVoiceService;
import com.farming.service.AgriVoiceSessionState;
import com.farming.service.SpeechService;
import org.springframework.stereotype.Component;

/**
 * Factory creating UI-attached AgriVoiceWidget instances wired to Spring services and session state.
 */
@Component
public class AgriVoiceFactory {

    private final AgriVoiceService voiceService;
    private final SpeechService speechService;
    private final SecurityService securityService;
    private final AgriVoiceSessionState sessionState;

    public AgriVoiceFactory(AgriVoiceService voiceService,
                            SpeechService speechService,
                            SecurityService securityService,
                            AgriVoiceSessionState sessionState) {
        this.voiceService = voiceService;
        this.speechService = speechService;
        this.securityService = securityService;
        this.sessionState = sessionState;
    }

    public AgriVoiceWidget createWidget() {
        return new AgriVoiceWidget(voiceService, speechService, securityService, sessionState);
    }
}
