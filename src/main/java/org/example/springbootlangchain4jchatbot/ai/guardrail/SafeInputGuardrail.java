package org.example.springbootlangchain4jchatbot.ai.guardrail;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;

import java.util.Set;

public class SafeInputGuardrail implements InputGuardrail {

    // Sensitive words
    private static final Set<String> sensitiveWords = Set.of("kill", "evil");

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String inputText = userMessage.singleText().toLowerCase();

        // split all input text by space
        String[] words = inputText.split("\\W+");

        for (String word : words) {
            if (sensitiveWords.contains(word)) {
                return fatal("Sensitive word detected : " + word);
            }
        }

        return success();
    }
}
