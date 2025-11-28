package com.assessment.opentrivia.service;

import com.assessment.opentrivia.util.HtmlEntityDecoder;
import com.assessment.opentrivia.model.OpenTriviaQuestionDTO;
import com.assessment.opentrivia.model.OpenTriviaResponse;
import com.assessment.opentrivia.model.UserAnswer;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OpenTriviaService {

    private final RestTemplate restTemplate;

    public OpenTriviaService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<OpenTriviaQuestionDTO> getOpenTriviaQuestions(int amount, HttpSession session) {
        String url = "https://opentdb.com/api.php?amount=" + amount;

        // Call API and get the response wrapper to extract the questions.
        OpenTriviaResponse response = restTemplate.getForObject(url, OpenTriviaResponse.class);

        // If API returns nothing, return an empty list.
        if (response == null || response.getResults() == null) {
            return Collections.emptyList();
        }

        // Create hashmap for storing correct answers
        Map<String, String> correctAnswers = new HashMap<>();

        // Shuffle answers so correct answer is in a random position
        List<OpenTriviaQuestionDTO> safeQuestions = response.getResults().stream().map(q -> {

            // Decode HTML entities
            String decodedQuestion = HtmlEntityDecoder.decodeHtmlEntities(q.getQuestion());
            String decodedCorrectAnswer = HtmlEntityDecoder.decodeHtmlEntities(q.getCorrect_answer());
            List<String> decodedIncorrectAnswers = HtmlEntityDecoder.decodeHtmlEntities(q.getIncorrect_answers());

            // Create shuffled answers
            List<String> allAnswers = new ArrayList<>();
            if (decodedIncorrectAnswers != null) {
                allAnswers.addAll(decodedIncorrectAnswers);
            }
            if (decodedCorrectAnswer != null) {
                allAnswers.add(decodedCorrectAnswer);
            }
            Collections.shuffle(allAnswers);

            // Store correct answers in hashmap
            correctAnswers.put(decodedQuestion, decodedCorrectAnswer);

            // Return DTO
            return new OpenTriviaQuestionDTO(
                    q.getCategory(),
                    q.getType(),
                    q.getDifficulty(),
                    decodedQuestion,
                    allAnswers
            );
        }).collect(Collectors.toList());

        // Store correct answers in session
        session.setAttribute("correctAnswers", correctAnswers);

        return safeQuestions;
    }

    public Map<String, Boolean> checkAnswers(List<UserAnswer> userAnswers, HttpSession session) {
        Map<String, Boolean> results = new HashMap<>();

        // Get correct answers from session
        Map<String, String> correctAnswers = (Map<String, String>) session.getAttribute("correctAnswers");

        if (correctAnswers == null) {
            // No quiz in session, all answers wrong and early exit
            for (UserAnswer ua : userAnswers) {
                results.put(ua.getQuestion(), false);
            }
            return results;
        }

        for (UserAnswer ua : userAnswers) {
            // Decode HTML entities
            String decodedUserQuestion = HtmlEntityDecoder.decodeHtmlEntities(ua.getQuestion());
            String correctAnswer = correctAnswers.get(decodedUserQuestion);
            String decodedUserAnswer = HtmlEntityDecoder.decodeHtmlEntities(ua.getSelectedAnswer());

            if (correctAnswer != null) {
                boolean isCorrect = correctAnswer.equals(decodedUserAnswer);
                results.put(ua.getQuestion(), isCorrect);
            } else {
                results.put(ua.getQuestion(), false); // Question not found in session
            }
        }

        return results;
    }
}
