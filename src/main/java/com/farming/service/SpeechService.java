package com.farming.service;

public interface SpeechService {

    record TranscriptionResult(boolean available, String transcript, String detectedLanguageCode, String statusMessage) {}

    record SynthesisResult(boolean backendAudioAvailable, byte[] audioBytes, String mimeType) {}

    TranscriptionResult transcribeAudio(byte[] audioBytes, String mimeType, String preferredLanguageCode, boolean autoDetect);

    SynthesisResult synthesizeSpeech(String text, String languageCode);

    boolean isBackendSpeechAvailable();
}
