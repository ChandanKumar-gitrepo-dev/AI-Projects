package com.aiagents;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Base Agent class — all specialized agents extend this.
 * Each agent has a name, role, instructions, and its own conversation memory.
 */
public class Agent {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL   = "claude-sonnet-4-6";
    private static final MediaType JSON  = MediaType.get("application/json");

    private final String name;
    private final String role;
    private final String instructions;
    private final String apiKey;
    private final OkHttpClient httpClient;
    private final ObjectMapper mapper;

    // Conversation memory: list of {role, content} maps
    private final List<ObjectNode> memory = new ArrayList<>();

    public Agent(String name, String role, String instructions, String apiKey) {
        this.name         = name;
        this.role         = role;
        this.instructions = instructions;
        this.apiKey       = apiKey;
        this.httpClient   = new OkHttpClient();
        this.mapper       = new ObjectMapper();
    }

    /**
     * Send a message to this agent and get a response.
     * Maintains conversation history for multi-turn context.
     */
    public String think(String userMessage) throws IOException {
        // Add user message to memory
        ObjectNode userMsg = mapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        memory.add(userMsg);

        // Build system prompt
        String systemPrompt = String.format(
            "You are %s, a %s.\n\n%s\n\nBe concise and focused on your role.",
            name, role, instructions
        );

        // Build request body
        ObjectNode body = mapper.createObjectNode();
        body.put("model", MODEL);
        body.put("max_tokens", 1024);
        body.put("system", systemPrompt);

        ArrayNode messages = mapper.createArrayNode();
        memory.forEach(messages::add);
        body.set("messages", messages);

        // Make API call
        Request request = new Request.Builder()
            .url(API_URL)
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("Content-Type", "application/json")
            .post(RequestBody.create(mapper.writeValueAsString(body), JSON))
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API error: " + response.code() + " " + response.body().string());
            }

            JsonNode responseJson = mapper.readTree(response.body().string());
            String reply = responseJson.get("content").get(0).get("text").asText();

            // Save assistant reply to memory
            ObjectNode assistantMsg = mapper.createObjectNode();
            assistantMsg.put("role", "assistant");
            assistantMsg.put("content", reply);
            memory.add(assistantMsg);

            return reply;
        }
    }

    /** Clear conversation memory */
    public void reset() {
        memory.clear();
    }

    public String getName() { return name; }
    public String getRole() { return role; }

    @Override
    public String toString() {
        return String.format("[%s] Role: %s | Memory: %d messages", name, role, memory.size());
    }
}
