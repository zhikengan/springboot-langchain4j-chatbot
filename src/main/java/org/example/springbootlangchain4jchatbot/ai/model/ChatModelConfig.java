package org.example.springbootlangchain4jchatbot.ai.model;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@Configuration
public class ChatModelConfig {
    private static final String MODEL_NAME = "llama3.1"; // try other local ollama model names
    private static final String EMBEDDING_NAME = "nomic-embed-text"; // try other local ollama model names
    private static final String BASE_URL = "http://localhost:11434"; // local ollama base url
    private static final int NUM_CTX = 4096; // context length, can be adjusted based on the model
    private static final int TIMEOUT_MINUTES = 10; // timeout for requests

    @Resource
    private ChatModelListener chatModelListener;

    @Bean
    public ChatModel llamaChatModel() {

        return OllamaChatModel.builder()
                .numCtx(NUM_CTX)
                .baseUrl(BASE_URL)
                .timeout(Duration.ofMinutes(TIMEOUT_MINUTES))
                .modelName(MODEL_NAME)
                .listeners(List.of(chatModelListener))
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return OllamaEmbeddingModel.builder()
                .baseUrl(BASE_URL)
                .modelName(EMBEDDING_NAME)
                .build();
    }

    @Bean
    public StreamingChatModel streamingLlamaChatModel() {
        return OllamaStreamingChatModel.builder()
                .numCtx(NUM_CTX)
                .baseUrl(BASE_URL)
                .timeout(Duration.ofMinutes(TIMEOUT_MINUTES))
                .modelName(MODEL_NAME)
                .listeners(List.of(chatModelListener))
                .build();
    }
}
