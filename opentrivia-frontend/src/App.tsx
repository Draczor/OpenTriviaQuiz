import { useState } from "react";
import { fetchQuestions, checkAnswers } from "../src/api/openTriviaApi";
import OpenTriviaQuestionComponent from "./components/openTriviaQuestion";
import type { OpenTriviaQuestion } from "../src/types/OpenTriviaQuestion";

function App() {
  const [questions, setQuestions] = useState<OpenTriviaQuestion[]>([]);
  const [answers, setAnswers] = useState<{ [key: number]: string }>({});
  const [score, setScore] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [quizStarted, setQuizStarted] = useState(false);

  const loadQuestions = async () => {
    try {
      const openTriviaQuestions = await fetchQuestions();

      setQuestions(openTriviaQuestions);
    } catch (err: any) {
      setError(err.message || "Failed to fetch questions");
    } finally {
      setLoading(false);
    }
  };

  if (!quizStarted) {
    return (
      <div style={{ textAlign: "center" }}>
        <h1>Open Trivia Quiz</h1>
        <button
          onClick={async () => {
            setQuizStarted(true);
            await loadQuestions();
          }}
        >
          Start Quiz
        </button>
      </div>
    );
  }

  const handleRetry = async () => {
    setAnswers({});
    setScore(null);
    setLoading(true);

    const newQuestions = await fetchQuestions();
    setQuestions(newQuestions);

    setLoading(false);
  };

  const handleSubmit = async () => {
    try {
      const payload = questions.map((q, i) => ({
        question: q.question,
        selectedAnswer: answers[i] || "",
      }));

      const result = await checkAnswers(payload);

      const correctCount = Object.values(result).filter(
        (isTrue) => isTrue
      ).length;

      setScore(correctCount);
    } catch (err: any) {
      setError(err.message || "Failed to submit answers");
    }
  };

  return (
    <div className="quiz">
      <h1>Open Trivia Quiz</h1>
      {loading ? (
        <p>Loading Questions...</p>
      ) : (
        <>
          {questions.map((q, i) => (
            <div key={i}>
              <OpenTriviaQuestionComponent
                question={q}
                selected={answers[i] || null}
                onSelect={(a) => setAnswers({ ...answers, [i]: a })}
              />
            </div>
          ))}

          <button onClick={handleSubmit}>Submit Answers</button>
          {score !== null && (
            <>
              <h2>
                You have {score} correct out of {questions.length}
              </h2>
              <button onClick={handleRetry}>New Quiz</button>
            </>
          )}
        </>
      )}
    </div>
  );
}

export default App;
