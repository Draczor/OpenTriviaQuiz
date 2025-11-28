package com.assessment.opentrivia.controller;

import com.assessment.opentrivia.model.OpenTriviaQuestionDTO;
import com.assessment.opentrivia.model.UserAnswer;
import com.assessment.opentrivia.service.OpenTriviaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OpenTriviaController {

    private final OpenTriviaService openTriviaService;

    public OpenTriviaController(OpenTriviaService openTriviaService) {
        this.openTriviaService = openTriviaService;
    }

    @GetMapping("/questions")
    public List<OpenTriviaQuestionDTO> getQuestions(@RequestParam(defaultValue = "10") int amount, HttpSession session) {
        return openTriviaService.getOpenTriviaQuestions(amount, session);
    }

    @PostMapping("/checkanswers")
    public Map<String, Boolean> checkAnswers(@RequestBody List<UserAnswer> answers, HttpSession session) {
        return openTriviaService.checkAnswers(answers, session);
    }
}