package com.assessment.opentrivia.model;

import java.util.List;

public class OpenTriviaQuestionDTO {

    private String category;
    private String type;
    private String difficulty;
    private String question;
    private List<String> allAnswers;

    // constructor
    public OpenTriviaQuestionDTO(String category, String type, String difficulty, String question, List<String> allAnswers) {
        this.category = category;
        this.type = type;
        this.difficulty = difficulty;
        this.question = question;
        this.allAnswers = allAnswers;
    }

    // Getters & setters
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public List<String> getAllAnswers() { return allAnswers; }
    public void setAllAnswers(List<String> all_answers) { this.allAnswers = all_answers; }
}
