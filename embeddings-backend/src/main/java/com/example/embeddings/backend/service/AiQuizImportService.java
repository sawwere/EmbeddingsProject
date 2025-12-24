package com.example.embeddings.backend.service;

import com.example.embeddings.backend.adapter.QuizAiClient;
import com.example.embeddings.backend.dto.AiQuizResponse;
import com.example.embeddings.backend.dto.QuestionDto;
import com.example.embeddings.backend.dto.QuizDto;
import com.example.embeddings.backend.entity.Quiz;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiQuizImportService {

    private final QuizAiClient aiClient;
    private final QuizService quizService;

    public Quiz generateAndSave(
            String title,
            String topic,
            int numQuestions
    ) {
        AiQuizResponse response = aiClient.generateQuiz(numQuestions, "llama3.2:3b");

        QuizDto dto = QuizDto.builder()
                .title(title != null ? title : response.getQuiz().getQuiz_title())
                .topic(topic)
                .questions(
                        response.getQuiz().getQuestions().stream()
                                .map(q -> QuestionDto.builder()
                                        .questionText(q.getQuestion())
                                        .correctAnswer(q.getCorrect_answer())
                                        .build())
                                .toList()
                )
                .build();

        return quizService.create(dto);
    }
}

