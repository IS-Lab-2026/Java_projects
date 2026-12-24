package com.notes.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.HttpRetryOptions;

import java.util.List;

/**
 * Service responsible for communicating with Google's Gemini API.
 */
public class GeminiService {

    // PLUG YOUR GOOGLE API KEY HERE (or set the GEMINI_API_KEY environment variable)
    private static final String API_KEY = "AQ.Ab8RN6Jw7kLABS7zGzqrIDF7OkEZ9pAmeRvdDdmEj47lHoEnBQ";
    private static final String PLACEHOLDER_KEY = "PASTE_YOUR_API_KEY_HERE";
    private static final List<String> MODEL_CANDIDATES = List.of(
            "gemini-3-flash-preview",
            "gemini-3.1-flash-lite",
            "gemini-3.8-flash"
    );

    private final String configuredApiKey;

    public GeminiService() {
        this(API_KEY);
    }

    public GeminiService(String apiKey) {
        this.configuredApiKey = apiKey;
    }

    public boolean hasApiKey() {
        return resolveApiKey() != null;
    }

    /**
     * Sends the given notes to Gemini and returns a simple bullet-point summary.
     */
    public String summarize(String noteContent) {
        if (noteContent == null || noteContent.isBlank()) {
            throw new IllegalArgumentException("Note content must not be empty.");
        }

        String apiKey = resolveApiKey();
        if (apiKey == null) {
            throw new IllegalStateException(
                    "Missing Gemini API key. Set API_KEY in GeminiService.java or set the GEMINI_API_KEY environment variable."
            );
        }

        HttpOptions httpOptions = HttpOptions.builder()
                .timeout(20_000)
                .retryOptions(HttpRetryOptions.builder().attempts(1))
                .build();

        Client client = Client.builder()
                .apiKey(apiKey)
                .httpOptions(httpOptions)
                .build();

        String prompt = "Summarize these notes using simple "
                + "English and bullet points:\n\n" + noteContent;

        RuntimeException lastError = null;
        for (String model : MODEL_CANDIDATES) {
            try {
                GenerateContentResponse response = client.models.generateContent(model, prompt, null);
                String summary = response.text();
                return summary != null ? summary.trim() : "";
            } catch (RuntimeException ex) {
                lastError = ex;
            }
        }
        throw lastError != null ? lastError : new IllegalStateException("Failed to generate summary.");
    }

    private String resolveApiKey() {
        if (configuredApiKey != null
                && !configuredApiKey.isBlank()
                && !configuredApiKey.equals(PLACEHOLDER_KEY)) {
            return configuredApiKey.trim();
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        return null;
    }
}
