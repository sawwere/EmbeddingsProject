package com.example.embeddings.backend.adapter;

import com.example.embeddings.backend.dto.AiQuizResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class QuizAiClient {

    private final RestClient restClient;

    public QuizAiClient(
            @Value("${quiz.ai.url:http://localhost:8000}") String baseUrl
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }


    public void addText(String text, String sourceName) {

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("text", text);
        form.add("source_name", sourceName);

        restClient.post()
                .uri("/add-text")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }
    public void addUrl(String url) {

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("url", url);

        restClient.post()
                .uri("/add-url")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }

    public void setModel(String modelName) {

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("model_name", modelName);

        restClient.post()
                .uri("/pull-model")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }


    public AiQuizResponse generateQuiz(int numQuestions, String model) {

        setModel(model);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("num_questions", String.valueOf(numQuestions));

        return restClient.post()
                .uri("/generate")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(AiQuizResponse.class);
    }

    public Map<String, Object> getContext() {

        return restClient.get()
                .uri("/context")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public void clearContext() {
        restClient.post()
                .uri("/clear")
                .retrieve()
                .toBodilessEntity();
    }
}
