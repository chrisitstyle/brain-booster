import type { FlashcardEditorItem } from "./types";

type EditedCard = Omit<FlashcardEditorItem, "localId">;

type FlashcardEdits =
  | { error: string }
  | { cardsToSave: EditedCard[]; removedFlashcardIds: number[] };

export function prepareFlashcardEdits(
  initialFlashcards: { flashcardId: number }[],
  editedFlashcards: FlashcardEditorItem[],
): FlashcardEdits {
  const removedIds = new Set(initialFlashcards.map((card) => card.flashcardId));
  const cardsToSave: EditedCard[] = [];

  for (const [index, card] of editedFlashcards.entries()) {
    const term = card.term.trim();
    const definition = card.definition.trim();

    if (card.flashcardId !== undefined) {
      removedIds.delete(card.flashcardId);
    } else if (!term && !definition) {
      continue;
    }

    if (!term || !definition) {
      const missing = [!term && "term", !definition && "definition"]
        .filter(Boolean)
        .join(" and ");
      return { error: `Enter the ${missing} for flashcard ${index + 1}.` };
    }

    cardsToSave.push({ flashcardId: card.flashcardId, term, definition });
  }

  if (cardsToSave.length === 0) {
    return { error: "At least one completed flashcard is required." };
  }

  return { cardsToSave, removedFlashcardIds: [...removedIds] };
}
