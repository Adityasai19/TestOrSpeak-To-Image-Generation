package com.codegnan.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Mono;

@Service
public class TextToImageService {

    private final WebClient webclient;
   // private final ObjectMapper objectMapper = new ObjectMapper();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apikey;

    public TextToImageService(
                              @Value("${gemini.image.url}") String apiurl,
                              @Value("${gemini.api.key}") String apikey) {

        this.webclient = WebClient.builder()
                .baseUrl(apiurl)
                .build();

       
        this.apikey = apikey;
    }

    public String generateImage(String rawPrompt, String orientation) {

        String cleanOrientation = orientation == null ? "landscape" : orientation.toLowerCase();

        String finalPrompt = "Generate a simple " + cleanOrientation +
                " 4K image exactly based on this description. " +
                "Do not add extra details. No text in the image.\n\n" + rawPrompt;

        Map<String, Object> payload = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", finalPrompt)
                        ))
                )
        );

        String jsonResponse = webclient.post()
                .uri(uriBuilder -> uriBuilder.queryParam("key", apikey).build())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(ex -> Mono.error(
                        new RuntimeException("Gemini API Error: " + ex.getMessage(), ex)))
                .block();

        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode dataNode = root.at("/candidates/0/content/parts/0/inline_data/data");

            if (dataNode.isMissingNode() || dataNode.isNull()) {
                throw new RuntimeException("Gemini response does not contain image data");
            }

            return dataNode.asText();

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini response: " + e.getMessage(), e);
        }
    }
}
