package com.farming.service;

/**
 * Languages supported by FarmCare AI Assistance.
 */
public enum SupportedLanguage {
    KANNADA("kn-IN", "Kannada (ಕನ್ನಡ)", "Kannada"),
    ENGLISH("en-IN", "English", "English"),
    HINDI("hi-IN", "Hindi (हिन्दी)", "Hindi"),
    TELUGU("te-IN", "Telugu (తెలుగు)", "Telugu"),
    TAMIL("ta-IN", "Tamil (தமிழ்)", "Tamil"),
    MALAYALAM("ml-IN", "Malayalam (മലയാളം)", "Malayalam");

    private final String bcp47Code;
    private final String displayName;
    private final String englishName;

    SupportedLanguage(String bcp47Code, String displayName, String englishName) {
        this.bcp47Code = bcp47Code;
        this.displayName = displayName;
        this.englishName = englishName;
    }

    public String getBcp47Code() {
        return bcp47Code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public static SupportedLanguage fromCode(String code) {
        if (code == null || code.isBlank()) {
            return ENGLISH;
        }

        String normalized = code.trim().toLowerCase();

        for (SupportedLanguage lang : values()) {
            if (lang.bcp47Code.toLowerCase().equals(normalized)
                    || lang.bcp47Code.substring(0, 2).equals(normalized)
                    || lang.englishName.toLowerCase().equals(normalized)) {
                return lang;
            }
        }

        return ENGLISH;
    }
}