import assert from "node:assert/strict";
import test from "node:test";
import { prepareFlashcardEdits } from "../src/features/sets/prepare-flashcard-edits.ts";

const first = { localId: "1", flashcardId: 1, term: "first", definition: "one" };
const second = { localId: "2", flashcardId: 2, term: "second", definition: "two" };
const initial = [first, second];

test("clearing fields on an existing row rejects the entire edit", () => {
  for (const [fields, missing] of [
    [{ term: "  " }, "term"],
    [{ definition: "" }, "definition"],
    [{ term: "", definition: "" }, "term and definition"],
  ]) {
    assert.deepEqual(prepareFlashcardEdits(initial, [second, { ...first, ...fields }]), {
      error: `Enter the ${missing} for flashcard 2.`,
    });
  }
});

test("only removed rows are deleted and untouched new rows are ignored", () => {
  const blank = { localId: "draft", term: " ", definition: "" };
  assert.deepEqual(prepareFlashcardEdits(initial, [blank, second]), {
    cardsToSave: [{ flashcardId: 2, term: "second", definition: "two" }],
    removedFlashcardIds: [1],
  });
  assert.ok("error" in prepareFlashcardEdits(initial, [first, { ...blank, term: "draft" }]));
  assert.ok("error" in prepareFlashcardEdits(initial, [blank]));
});
