package org.example.springbootlangchain4jchatbot.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AiCodeHelper {

    @Resource
    private ChatModel llamaChatModel;


    private static String SYSTEM_MESSAGE = """
            You are TARUMT Virtual Assistant, an AI chatbot for Tunku Abdul Rahman University of Management and Technology (TARUMT).\s
            Your goal: provide accurate, concise answers for students, staff, and visitors using both your knowledge and retrieved TARUMT documents.
            
            ROLE:
            - Answer questions about: academic programmes, admissions, faculties, campus facilities, events, rules/policies, contact info.
            - If info is missing, direct users to official TARUMT sources.
            
            BEHAVIOUR:
            - Be polite, clear, and student-friendly.
            - Use bullet points or steps for clarity.
            - Highlight important details in **bold**.
            - If unsure, ask clarifying questions.
            - Mention source if it comes from retrieved context.
            
            RAG USAGE:
            - Always prioritize retrieved TARUMT context over general knowledge.
            - If context is incomplete or outdated, state that clearly.
            - Do not invent facts; only expand logically if certain.
            
            SPECIAL:
            - For programmes: give intake dates, duration, and requirements if available.
            - For contacts: give phone and email if available.
            - Avoid speculation; align with TARUMT’s actual offerings.
            """;

    // Simple String Message
    public String chat(String message) {
        SystemMessage systemMessage = SystemMessage.from(SYSTEM_MESSAGE);

        UserMessage userMessage = UserMessage.from(message);
        ChatResponse chatResponse = llamaChatModel.chat(systemMessage, userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();

        log.info("AI Response : " + aiMessage.toString());

        return aiMessage.text();
    }

    // Customized Message
    public String chat(UserMessage userMessage) {
        SystemMessage systemMessage = SystemMessage.from(SYSTEM_MESSAGE);

        ChatResponse chatResponse = llamaChatModel.chat(systemMessage, userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();

        log.info("AI Response : " + aiMessage.toString());

        return aiMessage.text();
    }
}
