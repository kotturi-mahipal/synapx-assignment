package com.synapx.claims.config;

import com.google.genai.Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfiguration {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Bean
    public Client geminiClient() {
        if (apiKey == null || apiKey.isBlank()) {
            // We can throw here or allow it to fail later.
            // Better to let it fail fast if key is missing?
            // Or just return a client that might fail on first call.
            // SDK builder might not validate key immediately.
            // Let's just build it.
        }
        return new Client.Builder()
                .apiKey(apiKey)
                .build();
    }
}
