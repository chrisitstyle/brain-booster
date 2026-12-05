package com.brainbooster.flashcardset.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record FlashcardSetEditRequest(
        @NotBlank @Size(max = 100) String setName,
        @NotBlank String description,
        @NotEmpty List<@NotNull @Valid Card> flashcards,
        @NotNull List<@NotNull @Positive Long> removedFlashcardIds
) {
    public record Card(@Positive Long flashcardId, @NotBlank String term, @NotBlank String definition) {}
}
