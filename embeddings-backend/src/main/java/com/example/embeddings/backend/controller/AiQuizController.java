package com.example.embeddings.backend.controller;

import com.example.embeddings.backend.adapter.QuizAiClient;
import com.example.embeddings.backend.dto.QuestionDto;
import com.example.embeddings.backend.dto.QuizDto;
import com.example.embeddings.backend.entity.Quiz;
import com.example.embeddings.backend.service.AiQuizImportService;
import com.example.embeddings.backend.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ai")
@RequiredArgsConstructor
public class AiQuizController {

    private final QuizAiClient aiClient;
    private final QuizService quizService;


    @GetMapping
    public String page(Model model) {
        model.addAttribute("context", aiClient.getContext());
        return "admin/ai-generator";
    }

    @PostMapping("/add-text")
    public String addText(
            @RequestParam String sourceName,
            @RequestParam String text
    ) {
        aiClient.addText(text, sourceName);
        return "redirect:/admin/ai";
    }


    @PostMapping("/add-url")
    public String addUrl(@RequestParam String url) {
        aiClient.addUrl(url);
        return "redirect:/admin/ai";
    }


    @PostMapping("/clear")
    public String clearContext() {
        aiClient.clearContext();
        return "redirect:/admin/ai";
    }


    @PostMapping("/generate")
    public String generate(
            @RequestParam int questions,
            RedirectAttributes redirect
    ) {
        try {
            var aiQuiz = aiClient.generateQuiz(questions, "llama3.2:3b");

            QuizDto dto = QuizDto.builder()
                    .title(aiQuiz.getQuiz().getQuiz_title())
                    .topic("AI generated")
                    .questions(
                            aiQuiz.getQuiz().getQuestions().stream()
                                    .map(q -> QuestionDto.builder()
                                            .questionText(q.getQuestion())
                                            .correctAnswer(q.getCorrect_answer())
                                            .build())
                                    .toList()
                    )
                    .build();


            Quiz saved = quizService.create(dto);


            return "redirect:/admin/quizzes/" + saved.getId();

        } catch (HttpClientErrorException.BadRequest e) {
            redirect.addFlashAttribute("error",
                    "Ошибка генерации (400): " + e.getResponseBodyAsString());
            return "redirect:/admin/ai";

        } catch (Exception e) {
            redirect.addFlashAttribute("error",
                    "Ошибка генерации: " + e.getMessage());
            return "redirect:/admin/ai";
        }
    }

}
