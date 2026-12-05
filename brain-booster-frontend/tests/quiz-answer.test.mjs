import assert from "node:assert/strict";
import test from "node:test";
import { buildQuizQuestions } from "../src/components/games/game-utils.ts";
import { createQuizQuestionResult } from "../src/components/games/utils/gameQuestionResults.ts";

test("quiz answers for identical cards retain their respective flashcard IDs", () => {
  const cards = [11, 22].map((flashcardId) => ({
    flashcardId, setId: 1, term: "hello", definition: "cześć", starred: false,
  }));
  const questions = buildQuizQuestions(cards);
  for (const [questionOrder, question] of questions.entries()) {
    const result = createQuizQuestionResult(cards, question, questionOrder, question.correctAnswer, true);
    assert.equal(result.flashcardId, question.flashcardId);
    const skipped = createQuizQuestionResult(cards, question, questionOrder, "I don't know", false);
    assert.equal(skipped.flashcardId, question.flashcardId);
    assert.equal(skipped.wasCorrect, false);
  }

  const removedQuestion = questions.find((question) => question.flashcardId === 22);
  assert.equal(createQuizQuestionResult([cards[0]], removedQuestion, 0, "cześć", true), null);
});
