import {
  Radio,
  RadioGroup,
  FormControlLabel,
  FormControl,
  FormLabel,
} from "@mui/material";
import type { OpenTriviaQuestion } from "../types/OpenTriviaQuestion";

type OpenTriviaQuestionProps = {
  question: OpenTriviaQuestion;
  selected: string | null;
  onSelect: (answer: string) => void;
};

export default function OpenTriviaQuestionComponent({
  question,
  selected,
  onSelect,
}: OpenTriviaQuestionProps) {
  return (
    <FormControl
      component="fieldset"
      className="question-box"
      style={{ marginBottom: "1rem" }}
    >
      <FormLabel component="legend">{question.question}</FormLabel>

      <RadioGroup
        value={selected || ""}
        onChange={(e) => onSelect(e.target.value)}
      >
        {question.allAnswers.map((answer) => (
          <FormControlLabel
            key={`${question.question}-${answer}`}
            value={answer}
            control={<Radio />}
            label={answer}
          />
        ))}
      </RadioGroup>
    </FormControl>
  );
}
