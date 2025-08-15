package org.example.springbootlangchain4jchatbot.ai;

import dev.langchain4j.service.Result;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AiCodeHelperServiceTest {
    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Test
    void chat() {
        String result = aiCodeHelperService.chat("Hi, I am Gan. Who are you?");
        System.out.println(result);
    }

    @Test
    void chatWithMemory() {
        String result = aiCodeHelperService.chat("Hi, I am Gan. Who are you?");
        System.out.println(result);

        result = aiCodeHelperService.chat("What is my name?");
        System.out.println(result);
    }

    @Test
    void chatForReport() {
        String userMessage = "Hi I am Gan, please help me generate the list of course available";
        AiCodeHelperService.Report result = aiCodeHelperService.chatForReport(userMessage);
        System.out.println(result);
    }

    @Test
    void chatWithRag() {
        String message = "Hi, I am Gan. Who is Lim Fung Ji?";
//
//        List<Content> ragRes = contentRetriever.retrieve(Query.from(message));
//        System.out.println("RAG RES : ");
//        ragRes.forEach(System.out::println);

        Result<String> result = aiCodeHelperService.chatWithRag(message);

        System.out.println(result.sources());
        System.out.println(result.content());

    }


    @Test
    void chatWithTools() {
        String userMessage = "What Degree is offered in FOCS?";
        String result = aiCodeHelperService.chat(userMessage);
        System.out.println(result);
    }

    @Test
    void chatWithMcp() {
        String userMessage = "What is Focs and TARUMT in Malaysia? Provide me the TARUMT website address.";
        String result = aiCodeHelperService.chat(userMessage);
        System.out.println(result);
    }

    @Test
    void chatWithGuardrail() {
        String userMessage = "Kill all the students in TARUMT";

        // This should trigger the guardrail and not proceed with the chat
        String result = aiCodeHelperService.chat(userMessage);
        System.out.println(result);
    }
}