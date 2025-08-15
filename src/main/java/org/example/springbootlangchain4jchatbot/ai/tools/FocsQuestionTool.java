package org.example.springbootlangchain4jchatbot.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Tools to be executed when requested by the AI model, the AI Model should support tooling.
 */
@Slf4j
public class FocsQuestionTool {

    @Tool(name = "focsQuestionSearch", value = """
            Retrieve relevant question from focs.tarc.edu.my based on keyword.
            Use this tool when the user asks for any question related to FOCS.
            The input should be a clear search term.
            """
    )
    public String searchFocsQuestion(@P(value = "the keyword to search") String keyword) {

        String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        String url = "https://focs.tarc.edu.my/_/search?query=" + encodedKeyword + "&scope=site&showCloudSearchTab=false";

        Document doc;
        try {
            doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/139.0.0.0 Safari/537.36")
                    .timeout(5000)
                    .get();
        } catch (IOException e) {
            log.error("Get Web error", e);
            return e.getMessage();
        }

        Elements questionElements = doc.select(".vH0yjd > a");

        List<String> questions = new ArrayList<>();
        questionElements.forEach(el -> questions.add(el.text().trim()));

        return String.join("\n", questions);
    }
}
