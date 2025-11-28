package com.assessment.opentrivia;

import com.assessment.opentrivia.model.OpenTriviaQuestion;
import com.assessment.opentrivia.model.OpenTriviaQuestionDTO;
import com.assessment.opentrivia.model.OpenTriviaResponse;
import com.assessment.opentrivia.model.UserAnswer;
import com.assessment.opentrivia.service.OpenTriviaService;
import com.assessment.opentrivia.util.HtmlEntityDecoder;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenTriviaServiceTests {

    @Mock
    private RestTemplate restTemplate;
    @Mock
    private HttpSession session;
    @InjectMocks
    private OpenTriviaService service;

    @Test
    void getOpenTriviaQuestions_ShouldReturnEmptyList() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(OpenTriviaResponse.class)))
                .thenReturn(null);

        // Act
        List<OpenTriviaQuestionDTO> result = service.getOpenTriviaQuestions(10, session);

        // Assert
        assertTrue(result.isEmpty());
        verify(restTemplate).getForObject(contains("amount=10"), eq(OpenTriviaResponse.class));
    }

    @Test
    void getOpenTriviaQuestions_ShouldReturnQuestions_AndStoreCorrectAnswersInSession() {
        // Arrange
        OpenTriviaResponse mockResponse = new OpenTriviaResponse();

        // Create question with correct and incorrect answers
        OpenTriviaQuestion Question = new OpenTriviaQuestion();
        Question.setCategory("Science");
        Question.setType("boolean");
        Question.setDifficulty("easy");
        Question.setQuestion("Is 5 &gt; 3?");
        Question.setCorrect_answer("True");
        Question.setIncorrect_answers(Arrays.asList("False"));

        mockResponse.setResults(List.of(Question));

        when(restTemplate.getForObject(anyString(), eq(OpenTriviaResponse.class)))
                .thenReturn(mockResponse);

        // Act
        List<OpenTriviaQuestionDTO> result = service.getOpenTriviaQuestions(1, session);

        // Assert
        assertEquals(1, result.size());

        OpenTriviaQuestionDTO dto = result.get(0);
        assertEquals("Science", dto.getCategory());
        assertEquals("boolean", dto.getType());
        assertEquals("easy", dto.getDifficulty());
        assertEquals("Is 5 > 3?", dto.getQuestion());

        // Should contain both correct and incorrect answers that are shuffled
        List<String> allAnswers = dto.getAllAnswers();
        assertEquals(2, allAnswers.size());
        assertTrue(allAnswers.contains("True"));
        assertTrue(allAnswers.contains("False"));

        // Verify session storage
        verify(session, times(1)).setAttribute(eq("correctAnswers"), any(Map.class));
    }

    @Test
    void getOpenTriviaQuestions_ShouldReturnQuestionWithMultipleChoice() {
        // Arrange
        OpenTriviaResponse mockResponse = new OpenTriviaResponse();

        OpenTriviaQuestion Question = new OpenTriviaQuestion();
        Question.setCategory("Geography");
        Question.setType("multiple");
        Question.setDifficulty("medium");
        Question.setQuestion("What is the capital of France?");
        Question.setCorrect_answer("Paris");
        Question.setIncorrect_answers(Arrays.asList("London", "Berlin", "Madrid"));

        mockResponse.setResults(List.of(Question));

        when(restTemplate.getForObject(anyString(), eq(OpenTriviaResponse.class)))
                .thenReturn(mockResponse);

        // Act
        List<OpenTriviaQuestionDTO> result = service.getOpenTriviaQuestions(1, session);

        // Assert
        assertEquals(1, result.size());

        OpenTriviaQuestionDTO dto = result.get(0);
        List<String> allAnswers = dto.getAllAnswers();
        assertEquals(4, allAnswers.size());
        assertTrue(allAnswers.contains("Paris"));
        assertTrue(allAnswers.contains("London"));
        assertTrue(allAnswers.contains("Berlin"));
        assertTrue(allAnswers.contains("Madrid"));

        verify(session).setAttribute(eq("correctAnswers"), any(Map.class));
    }


    @Test
    void checkAnswers_ShouldReturnFalse_WhenSessionReturnsNull() {
        // Arrange
        when(session.getAttribute("correctAnswers")).thenReturn(null);

        List<UserAnswer> userAnswers = List.of(
                new UserAnswer("Random question", "True")
        );

        // Act
        Map<String, Boolean> result = service.checkAnswers(userAnswers, session);

        // Assert
        assertFalse(result.get("Random question"));
        verify(session).getAttribute("correctAnswers");
    }

    @Test
    void checkAnswers_ShouldReturnTrueTwiceAndFalseOnce() {
        // Arrange
        Map<String, String> correctAnswersMap = new HashMap<>();
        correctAnswersMap.put("Question1", "True");
        correctAnswersMap.put("Question2", "False");
        correctAnswersMap.put("What is 60 + 7", "67");

        when(session.getAttribute("correctAnswers")).thenReturn(correctAnswersMap);

        List<UserAnswer> userAnswers = List.of(
                new UserAnswer("Question1", "True"),
                new UserAnswer("Question2", "True"), // Incorrect answer on purpose
                new UserAnswer("What is 60 + 7", "67")
        );

        // Act
        Map<String, Boolean> result = service.checkAnswers(userAnswers, session);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.get("Question1"));
        assertFalse(result.get("Question2"));
        assertTrue(result.get("What is 60 + 7"));
    }

    @Test
    void checkAnswers_ShouldReturnFalse_WhenQuestionNotFoundInSession() {
        // Arrange
        Map<String, String> correctAnswersMap = new HashMap<>();
        correctAnswersMap.put("Question1", "True");
        when(session.getAttribute("correctAnswers")).thenReturn(correctAnswersMap);

        List<UserAnswer> userAnswers = List.of(
                new UserAnswer("NonExistentQuestion", "True")
        );

        // Act
        Map<String, Boolean> result = service.checkAnswers(userAnswers, session);

        // Assert
        assertFalse(result.get("NonExistentQuestion"));
    }

    // HtmlEntityDecoder Tests
    @Test
    void decodeHtmlEntities_shouldDecodeHtmlEntitiesInString() {
        // Arrange
        String input = "&amp; &lt; &gt; &quot; &copy; &reg;";
        String expected = "& < > \" © ®";

        // Act
        String result = HtmlEntityDecoder.decodeHtmlEntities(input);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void decodeHtmlEntities_ShouldDecodeHtmlElementsInList() {
        // Arrange
        List<String> input = Arrays.asList(
                "&amp;",
                "&lt;",
                "&gt;"
        );

        List<String> expected = Arrays.asList(
                "&",
                "<",
                ">"
        );

        // Act
        List<String> result = HtmlEntityDecoder.decodeHtmlEntities(input);

        // Assert
        assertEquals(expected, result);
    }
}