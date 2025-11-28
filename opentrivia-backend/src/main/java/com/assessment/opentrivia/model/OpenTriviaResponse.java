package com.assessment.opentrivia.model;

import java.util.List;

public class OpenTriviaResponse {
    private int response_code;
    private List<OpenTriviaQuestion> results;

    public int getResponse_code() { return response_code; }
    public void setResponse_code(int response_code) { this.response_code = response_code; }

    public List<OpenTriviaQuestion> getResults() { return results; }
    public void setResults(List<OpenTriviaQuestion> results) { this.results = results; }
}