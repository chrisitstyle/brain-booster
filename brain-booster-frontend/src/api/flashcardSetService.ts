import { apiRequest } from "@/api/apiClient";

export interface CreateFlashcardSetData {
  setName: string;
  description: string;
  flashcards: CreateFlashcardContentData[];
}

export interface CreateFlashcardContentData {
  term: string;
  definition: string;
}

export interface UpdateFlashcardSetData {
  setName: string;
  description: string;
}

export interface FlashcardSetEdit extends UpdateFlashcardSetData {
  flashcards: (CreateFlashcardContentData & { flashcardId?: number })[];
  removedFlashcardIds: number[];
}

export function saveFlashcardSetEdit(
  setId: string,
  editId: string,
  data: FlashcardSetEdit,
  token: string,
) {
  return apiRequest<void>(`/flashcard-sets/${setId}/edits/${editId}`, {
    method: "PUT",
    token,
    body: data,
    responseType: "void",
    fallbackMessage: "Failed to save study set.",
  });
}

export interface FlashcardSet {
  setId: number;
  user: {
    nickname: string;
    createdAt: string;
  };
  setName: string;
  description: string;
  createdAt: string;
  termCount: number;
}

export async function addFlashcardSet(
  data: CreateFlashcardSetData,
  token: string,
): Promise<FlashcardSet> {
  return apiRequest<FlashcardSet>("/flashcard-sets", {
    method: "POST",
    token,
    body: data,
    fallbackMessage: "Failed to create study set",
  });
}

export async function getFlashcardSetById(
  setId: string | number,
): Promise<FlashcardSet> {
  return apiRequest<FlashcardSet>(`/flashcard-sets/${setId}`, {
    fallbackMessage: "Failed to fetch flashcard set details",
  });
}

export async function updateFlashcardSetById(
  setId: string | number,
  data: UpdateFlashcardSetData,
  token: string,
): Promise<FlashcardSet> {
  return apiRequest<FlashcardSet>(`/flashcard-sets/${setId}`, {
    method: "PATCH",
    token,
    body: data,
    fallbackMessage: "Failed to update flashcard set",
  });
}

export async function deleteFlashcardSet(
  setId: string | number,
  token: string,
): Promise<void> {
  return apiRequest<void>(`/flashcard-sets/${setId}`, {
    method: "DELETE",
    token,
    responseType: "void",
    fallbackMessage: "Failed to delete flashcard set",
  });
}
