package com.farming.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/**
 * Backend Speech-to-Text and Text-to-Speech integration supporting English, Kannada, Hindi,
 * Telugu, Tamil, Malayalam, Marathi, and Bengali without exposing API credentials to the client.
 */
@Service
public class SpeechServiceImpl implements SpeechService {

    private static final List<String> ALL_STT_CODES = List.of(
            "en-IN", "kn-IN", "hi-IN", "te-IN", "ta-IN", "ml-IN", "mr-IN", "bn-IN"
    );

    private final AiGatewayClient aiClient;

    public SpeechServiceImpl(AiGatewayClient aiClient) {
        this.aiClient = aiClient;
    }

    @Override
    public boolean isBackendSpeechAvailable() {
        return !aiClient.getGoogleSpeechApiKey().isBlank() || aiClient.isAiConfigured();
    }

    @Override
    public TranscriptionResult transcribeAudio(byte[] audioBytes, String mimeType,
                                             String preferredLanguageCode, boolean autoDetect) {
        if (audioBytes == null || audioBytes.length == 0) {
            return new TranscriptionResult(false, "", preferredLanguageCode, "No audio recorded.");
        }

        String googleKey = aiClient.getGoogleSpeechApiKey();
        if (!googleKey.isBlank()) {
            try {
                return callGoogleStt(audioBytes, preferredLanguageCode, autoDetect, googleKey);
            } catch (Exception ex) {
                return new TranscriptionResult(false, "", preferredLanguageCode,
                        "Google Speech recognition failed: " + ex.getMessage());
            }
        }

        if (aiClient.isAiConfigured()) {
            if ("openai".equals(aiClient.getProvider())) {
                try {
                    return callOpenAiWhisper(audioBytes, mimeType, preferredLanguageCode, autoDetect);
                } catch (Exception ex) {
                    return new TranscriptionResult(false, "", preferredLanguageCode,
                            "OpenAI transcription failed: " + ex.getMessage());
                }
            } else {
                try {
                    return callGeminiAudioStt(audioBytes, mimeType, preferredLanguageCode, autoDetect);
                } catch (Exception ex) {
                    return new TranscriptionResult(false, "", preferredLanguageCode,
                            "Voice transcription failed: " + ex.getMessage());
                }
            }
        }

        return new TranscriptionResult(false, "", preferredLanguageCode,
                "Backend speech API key is not configured. Using browser voice or typed input.");
    }

    @Override
    public SynthesisResult synthesizeSpeech(String text, String languageCode) {
        if (text == null || text.isBlank()) {
            return new SynthesisResult(false, new byte[0], "");
        }

        String trimmed = text.length() > 1400 ? text.substring(0, 1400) : text;
        String googleKey = aiClient.getGoogleSpeechApiKey();
        if (!googleKey.isBlank()) {
            try {
                byte[] mp3 = callGoogleTts(trimmed, languageCode, googleKey);
                if (mp3.length > 0) {
                    return new SynthesisResult(true, mp3, "audio/mpeg");
                }
            } catch (Exception ignored) {
                // Fall back cleanly to browser speech synthesis
            }
        }

        if (aiClient.isAiConfigured() && "openai".equals(aiClient.getProvider())) {
            try {
                byte[] mp3 = callOpenAiTts(trimmed);
                if (mp3.length > 0) {
                    return new SynthesisResult(true, mp3, "audio/mpeg");
                }
            } catch (Exception ignored) {
                // Fall back cleanly to browser speech synthesis
            }
        }

        return new SynthesisResult(false, new byte[0], "");
    }

    private TranscriptionResult callGeminiAudioStt(byte[] audioBytes, String mimeType,
                                                   String preferredLang, boolean autoDetect) {
        String cleanMime = (mimeType != null && !mimeType.isBlank()) ? mimeType.split(";")[0].trim() : "audio/webm";
        String sys = """
                You are a multilingual speech transcription engine for Indian and English agricultural speech.
                Transcribe the spoken audio accurately in its original script or language.
                Identify the spoken language as one of: en-IN, kn-IN, hi-IN, te-IN, ta-IN, ml-IN, mr-IN, bn-IN.
                Return ONLY valid JSON:
                {"detectedLanguage": "en-IN", "transcript": "exact spoken words"}
                """;
        String prompt = autoDetect
                ? "Transcribe this farmer's voice message and detect the language."
                : "Transcribe this farmer's voice message (expected language: " + preferredLang + ").";

        JsonNode json = aiClient.generateMultimodalJson(sys, prompt, audioBytes, cleanMime);
        String transcript = json.path("transcript").asText("").trim();
        String detected = SupportedLanguage.fromCode(json.path("detectedLanguage").asText(preferredLang)).getBcp47Code();
        if (transcript.isBlank()) {
            return new TranscriptionResult(false, "", detected, "Could not hear clear speech. Please try again or type your question.");
        }
        return new TranscriptionResult(true, transcript, detected, "Transcribed via AgriVoice AI.");
    }

    private TranscriptionResult callGoogleStt(byte[] audioBytes, String preferredLang,
                                              boolean autoDetect, String googleKey) throws Exception {
        ObjectMapper mapper = aiClient.getObjectMapper();
        ObjectNode config = mapper.createObjectNode();
        config.put("encoding", "WEBM_OPUS");
        config.put("languageCode", preferredLang != null ? preferredLang : "en-IN");
        config.put("enableAutomaticPunctuation", true);
        if (autoDetect) {
            ArrayNode alts = mapper.createArrayNode();
            for (String code : ALL_STT_CODES) {
                if (!code.equals(config.get("languageCode").asText())) {
                    alts.add(code);
                }
            }
            config.set("alternativeLanguageCodes", alts);
        }

        ObjectNode audio = mapper.createObjectNode();
        audio.put("content", Base64.getEncoder().encodeToString(audioBytes));

        ObjectNode root = mapper.createObjectNode();
        root.set("config", config);
        root.set("audio", audio);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://speech.googleapis.com/v1/speech:recognize?key=" + googleKey))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(root)))
                .build();

        HttpResponse<String> response = aiClient.getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("HTTP " + response.statusCode());
        }
        JsonNode json = mapper.readTree(response.body());
        JsonNode firstResult = json.path("results").path(0);
        String transcript = firstResult.path("alternatives").path(0).path("transcript").asText("").trim();
        String detected = SupportedLanguage.fromCode(
                firstResult.path("languageCode").asText(preferredLang)).getBcp47Code();
        return new TranscriptionResult(!transcript.isBlank(), transcript, detected,
                transcript.isBlank() ? "No speech detected." : "Transcribed via Google Cloud Speech.");
    }

    private TranscriptionResult callOpenAiWhisper(byte[] audioBytes, String mimeType,
                                                  String preferredLang, boolean autoDetect) throws Exception {
        String boundary = "----FarmCareBoundary" + UUID.randomUUID();
        String ext = (mimeType != null && mimeType.contains("ogg")) ? "ogg" : "webm";
        StringBuilder sb = new StringBuilder();
        sb.append("--").append(boundary).append("\r\n")
                .append("Content-Disposition: form-data; name=\"model\"\r\n\r\n")
                .append("whisper-1\r\n");
        if (!autoDetect && preferredLang != null && preferredLang.length() >= 2) {
            sb.append("--").append(boundary).append("\r\n")
                    .append("Content-Disposition: form-data; name=\"language\"\r\n\r\n")
                    .append(preferredLang, 0, 2).append("\r\n");
        }
        sb.append("--").append(boundary).append("\r\n")
                .append("Content-Disposition: form-data; name=\"file\"; filename=\"voice.").append(ext).append("\"\r\n")
                .append("Content-Type: ").append(mimeType != null ? mimeType : "audio/webm").append("\r\n\r\n");

        byte[] prefix = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] suffix = ("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);
        byte[] body = new byte[prefix.length + audioBytes.length + suffix.length];
        System.arraycopy(prefix, 0, body, 0, prefix.length);
        System.arraycopy(audioBytes, 0, body, prefix.length, audioBytes.length);
        System.arraycopy(suffix, 0, body, prefix.length + audioBytes.length, suffix.length);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/audio/transcriptions"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + aiClient.getApiKey())
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpResponse<String> response = aiClient.getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("HTTP " + response.statusCode());
        }
        JsonNode json = aiClient.getObjectMapper().readTree(response.body());
        String transcript = json.path("text").asText("").trim();
        return new TranscriptionResult(!transcript.isBlank(), transcript, preferredLang, "Transcribed via Whisper.");
    }

    private byte[] callGoogleTts(String text, String languageCode, String googleKey) throws Exception {
        ObjectMapper mapper = aiClient.getObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        root.set("input", mapper.createObjectNode().put("text", text));
        root.set("voice", mapper.createObjectNode()
                .put("languageCode", languageCode != null ? languageCode : "en-IN")
                .put("ssmlGender", "FEMALE"));
        root.set("audioConfig", mapper.createObjectNode().put("audioEncoding", "MP3"));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://texttospeech.googleapis.com/v1/text:synthesize?key=" + googleKey))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(root)))
                .build();

        HttpResponse<String> response = aiClient.getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            return new byte[0];
        }
        String audioContent = mapper.readTree(response.body()).path("audioContent").asText("");
        return audioContent.isBlank() ? new byte[0] : Base64.getDecoder().decode(audioContent);
    }

    private byte[] callOpenAiTts(String text) throws Exception {
        ObjectMapper mapper = aiClient.getObjectMapper();
        ObjectNode root = mapper.createObjectNode()
                .put("model", "tts-1")
                .put("voice", "alloy")
                .put("input", text);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/audio/speech"))
                .timeout(Duration.ofSeconds(25))
                .header("Authorization", "Bearer " + aiClient.getApiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(root)))
                .build();

        HttpResponse<byte[]> response = aiClient.getHttpClient().send(request, HttpResponse.BodyHandlers.ofByteArray());
        return (response.statusCode() >= 200 && response.statusCode() < 300) ? response.body() : new byte[0];
    }
}
