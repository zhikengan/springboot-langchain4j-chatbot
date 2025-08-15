package org.example.springbootlangchain4jchatbot.ai.listener;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.ChatResponseMetadata;
import dev.langchain4j.model.ollama.OllamaChatRequestParameters;
import dev.langchain4j.model.output.TokenUsage;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class ChatModelListenerConfig {

    @Bean
    public ChatModelListener listener() {
        return new ChatModelListener() {

            @Override
            public void onRequest(ChatModelRequestContext requestContext) {
                ChatRequest chatRequest = requestContext.chatRequest();

                List<ChatMessage> messages = chatRequest.messages();
                System.out.println(messages);

                ChatRequestParameters parameters = chatRequest.parameters();
                System.out.println(parameters.modelName());
                System.out.println(parameters.temperature());
                System.out.println(parameters.topP());
                System.out.println(parameters.topK());
                System.out.println(parameters.frequencyPenalty());
                System.out.println(parameters.presencePenalty());
                System.out.println(parameters.maxOutputTokens());
                System.out.println(parameters.stopSequences());
                System.out.println(parameters.toolSpecifications());
                System.out.println(parameters.toolChoice());
                System.out.println(parameters.responseFormat());

                if (parameters instanceof OllamaChatRequestParameters ollamaParameters) {
                    System.out.println(ollamaParameters.numCtx());
                    System.out.println(ollamaParameters.seed());
                    System.out.println(ollamaParameters.repeatPenalty());
                }

                System.out.println(requestContext.modelProvider());

                Map<Object, Object> attributes = requestContext.attributes();
                attributes.put("my-attribute", "my-value");
            }

            @Override
            public void onResponse(ChatModelResponseContext responseContext) {
                ChatResponse chatResponse = responseContext.chatResponse();

                AiMessage aiMessage = chatResponse.aiMessage();
                System.out.println(aiMessage);

                ChatResponseMetadata metadata = chatResponse.metadata();
                System.out.println(metadata.id());
                System.out.println(metadata.modelName());
                System.out.println(metadata.finishReason());

                TokenUsage tokenUsage = metadata.tokenUsage();
                System.out.println(tokenUsage.inputTokenCount());
                System.out.println(tokenUsage.outputTokenCount());
                System.out.println(tokenUsage.totalTokenCount());

                ChatRequest chatRequest = responseContext.chatRequest();
                System.out.println(chatRequest);

                System.out.println(responseContext.modelProvider());

                Map<Object, Object> attributes = responseContext.attributes();
                System.out.println(attributes.get("my-attribute"));
            }

            @Override
            public void onError(ChatModelErrorContext errorContext) {
                Throwable error = errorContext.error();
                error.printStackTrace();

                ChatRequest chatRequest = errorContext.chatRequest();
                System.out.println(chatRequest);

                System.out.println(errorContext.modelProvider());

                Map<Object, Object> attributes = errorContext.attributes();
                System.out.println(attributes.get("my-attribute"));
            }
        };
    }
}
