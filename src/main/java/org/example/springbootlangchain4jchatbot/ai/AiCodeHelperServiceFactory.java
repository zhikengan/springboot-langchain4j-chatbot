package org.example.springbootlangchain4jchatbot.ai;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.example.springbootlangchain4jchatbot.ai.guardrail.SafeInputGuardrail;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiCodeHelperServiceFactory {

    @Resource
    private ChatModel llamaChatModel;

    @Resource
    private ContentRetriever contentRetriever;

    @Resource
    private McpToolProvider mcpToolProvider;

    @Resource
    private StreamingChatModel streamingLlamaChatModel;

    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);

        return AiServices
                .builder(AiCodeHelperService.class)
                .chatModel(llamaChatModel)
                .streamingChatModel(streamingLlamaChatModel) // Use streaming chat model for real-time responses
//                .chatMemory(chatMemory)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(10)) // Use a memory provider to create a new chat memory for each session
//                .contentRetriever(contentRetriever) // Uncomment this line if you want to use RAG (Retrieval-Augmented Generation), currently using MCP (Multi-Context Processing) for tools
//                .tools(new FocsQuestionTool())
//                .toolProvider(mcpToolProvider)
                .inputGuardrails(new SafeInputGuardrail()) // Guardrail to ensure safe input, Can be annotated in the Service class
                .build();
    }
}
