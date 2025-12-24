package com.example.embeddings.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class AiQuizResponse {

    private boolean success;
    private Quiz quiz;

    @Data
    public static class Quiz {
        private String quiz_title;
        private List<Question> questions;
    }

    @Data
    public static class Question {
        private String question;
        private String correct_answer;
        private String topic;
    }
}

