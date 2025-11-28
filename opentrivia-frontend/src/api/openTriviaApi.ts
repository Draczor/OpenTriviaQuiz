import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080/api",
  headers: {
    "Content-Type": "application/json",
  },
});

export const fetchQuestions = async () => {
  const res = await api.get("/questions", { withCredentials: true });
  return res.data;
};

export const checkAnswers = async (
  payload: { question: string; selectedAnswer: string }[]
): Promise<Record<string, boolean>> => {
  const res = await api.post<Record<string, boolean>>(
    "/checkanswers",
    payload,
    { withCredentials: true }
  );
  return res.data;
};
