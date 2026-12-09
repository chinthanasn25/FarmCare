package com.farming.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Secure backend client for external AI multimodal and text generation APIs.
 * Reads API credentials exclusively from Spring environment properties.
 */
@Service
public class AiGatewayClient {

    private final String provider;
    private final String apiKey;
    private final String model;
    private final String googleSpeechApiKey;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public AiGatewayClient(
            @Value("${farmcare.ai.provider:gemini}") String provider,
            @Value("${farmcare.ai.api-key:}") String apiKey,
            @Value("${farmcare.ai.model:gemini-2.5-flash}") String model,
            @Value("${farmcare.speech.google-api-key:}") String googleSpeechApiKey,
            ObjectMapper objectMapper) {
        this.provider = provider != null ? provider.trim().toLowerCase() : "gemini";
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model != null && !model.isBlank() ? model.trim() : "gemini-2.5-flash";
        this.googleSpeechApiKey = googleSpeechApiKey != null ? googleSpeechApiKey.trim() : "";
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public boolean isAiConfigured() {
        return !apiKey.isBlank();
    }

    public String getProvider() {
        return provider;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getGoogleSpeechApiKey() {
        return googleSpeechApiKey;
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public HttpClient getHttpClient() {
        return httpClient;
    }

    public String generateText(String systemInstruction, String userPrompt) {
        requireAiKey();
        if ("openai".equals(provider)) {
            return callOpenAiChat(systemInstruction, userPrompt, null, null, false);
        }
        return callGemini(systemInstruction, userPrompt, null, null, false);
    }

    public JsonNode generateMultimodalJson(String systemInstruction, String userPrompt,
                                           byte[] mediaBytes, String mimeType) {
        requireAiKey();
        String raw = "openai".equals(provider)
                ? callOpenAiChat(systemInstruction, userPrompt, mediaBytes, mimeType, true)
                : callGemini(systemInstruction, userPrompt, mediaBytes, mimeType, true);
        return parseJsonLenient(raw);
    }

    private void requireAiKey() {
        if (!isAiConfigured()) {
            throw new AiConfigurationException(
                    "AI service credentials are not configured on the server. " +
                    "Please set the FARMCARE_AI_API_KEY environment variable and restart FarmCare."
            );
        }
    }

    private String callGemini(String systemInstruction, String userPrompt,
                              byte[] mediaBytes, String mimeType, boolean expectJson) {
        try {
            ObjectNode root = objectMapper.createObjectNode();

            ObjectNode sys = objectMapper.createObjectNode();
            sys.set("parts", objectMapper.createArrayNode()
                    .add(objectMapper.createObjectNode().put("text", systemInstruction)));
            root.set("systemInstruction", sys);

            ArrayNode parts = objectMapper.createArrayNode();
            parts.add(objectMapper.createObjectNode().put("text", userPrompt));
            if (mediaBytes != null && mediaBytes.length > 0 && mimeType != null) {
                ObjectNode inlineData = objectMapper.createObjectNode();
                inlineData.put("mimeType", mimeType);
                inlineData.put("data", Base64.getEncoder().encodeToString(mediaBytes));
                parts.add(objectMapper.createObjectNode().set("inlineData", inlineData));
            }
            ObjectNode content = objectMapper.createObjectNode();
            content.put("role", "user");
            content.set("parts", parts);
            root.set("contents", objectMapper.createArrayNode().add(content));

            ObjectNode genConfig = objectMapper.createObjectNode();
            genConfig.put("temperature", 0.2);
            if (expectJson) {
                genConfig.put("responseMimeType", "application/json");
            }
            root.set("generationConfig", genConfig);

            String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                    + model + ":generateContent?key=" + apiKey;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(45))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
    System.err.println("Gemini HTTP Status: " + response.statusCode());
    System.err.println("Gemini Error Response: " + response.body());

    throw new IllegalStateException(
            "AI provider returned HTTP " + response.statusCode()
    );
}

            JsonNode json = objectMapper.readTree(response.body());
            JsonNode textNode = json.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                throw new IllegalStateException("AI provider returned an empty response.");
            }
            return textNode.asText();
        } catch (AiConfigurationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to reach AI analysis service: " + ex.getMessage(), ex);
        }
    }

    private String callOpenAiChat(String systemInstruction, String userPrompt,
                                  byte[] mediaBytes, String mimeType, boolean expectJson) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", "gemini-2.5-flash".equals(model) ? "gpt-4o-mini" : model);
            root.put("temperature", 0.2);
            if (expectJson) {
                root.set("response_format", objectMapper.createObjectNode().put("type", "json_object"));
            }

            ArrayNode messages = objectMapper.createArrayNode();
            messages.add(objectMapper.createObjectNode()
                    .put("role", "system")
                    .put("content", systemInstruction));

            if (mediaBytes != null && mediaBytes.length > 0 && mimeType != null && mimeType.startsWith("image/")) {
                ArrayNode userParts = objectMapper.createArrayNode();
                userParts.add(objectMapper.createObjectNode().put("type", "text").put("text", userPrompt));
                ObjectNode imgUrl = objectMapper.createObjectNode()
                        .put("url", "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(mediaBytes));
                userParts.add(objectMapper.createObjectNode()
                        .put("type", "image_url")
                        .set("image_url", imgUrl));
                messages.add(objectMapper.createObjectNode()
                        .put("role", "user")
                        .set("content", userParts));
            } else {
                messages.add(objectMapper.createObjectNode()
                        .put("role", "user")
                        .put("content", userPrompt));
            }
            root.set("messages", messages);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(45))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("AI provider returned HTTP " + response.statusCode());
            }

            JsonNode json = objectMapper.readTree(response.body());
            String content = json.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                throw new IllegalStateException("AI provider returned an empty response.");
            }
            return content;
        } catch (AiConfigurationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to reach AI analysis service: " + ex.getMessage(), ex);
        }
    }

    private JsonNode parseJsonLenient(String raw) {
        try {
            String trimmed = raw.trim();
            if (trimmed.startsWith("```")) {
                int firstNewline = trimmed.indexOf('\n');
                int lastFence = trimmed.lastIndexOf("```");
                if (firstNewline > 0 && lastFence > firstNewline) {
                    trimmed = trimmed.substring(firstNewline + 1, lastFence).trim();
                }
            }
            return objectMapper.readTree(trimmed);
        } catch (Exception ex) {
            throw new IllegalStateException("AI response could not be parsed as structured JSON.", ex);
        }
    }
}
