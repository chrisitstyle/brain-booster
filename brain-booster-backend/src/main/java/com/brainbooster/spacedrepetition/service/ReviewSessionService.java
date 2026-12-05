package com.brainbooster.spacedrepetition.service;

import com.brainbooster.exception.ResourceNotFoundException;
import com.brainbooster.flashcard.Flashcard;
import com.brainbooster.flashcard.FlashcardRepository;
import com.brainbooster.flashcardset.FlashcardSetRepository;
import com.brainbooster.security.CurrentUserProvider;
import com.brainbooster.spacedrepetition.dto.ReviewCardDTO;
import com.brainbooster.spacedrepetition.state.FlashcardReviewStateRepository;
import com.brainbooster.spacedrepetition.state.ReviewStage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Builds FSRS review queues for flashcard sets owned by the current user.
 *
 * <p>Due cards are presented before new cards. Daily capacity is
 * shared across all sets and calculated from persisted review history.
 *
 * <p>LEARNING and RELEARNING cards remain available even when
 * ordinary review limits have been reached.
 */
@Service
@RequiredArgsConstructor
public class ReviewSessionService {

    private final FlashcardSetRepository flashcardSetRepository;
    private final FlashcardRepository flashcardRepository;
    private final FlashcardReviewStateRepository reviewStateRepository;
    private final ReviewDailyLimitService reviewDailyLimitService;
    private final CurrentUserProvider currentUserProvider;
    private final Clock clock;

    /**
     * Returns due and new flashcards within the user's daily limits.
     *
     * @param setId flashcard set identifier
     * @return ordered cards available for review
     */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<ReviewCardDTO> getReviewQueue(Long setId) {
        Long userId = currentUserProvider.getCurrentUser().userId();

        Long ownerId = flashcardSetRepository.findOwnerId(setId)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard set not found."));
        if (!userId.equals(ownerId)) {
            throw new AccessDeniedException("You can only review flashcards from your own sets.");
        }

        Instant currentTime = clock.instant();

        ReviewDailyAllowance allowance = reviewDailyLimitService.getAllowance(userId, currentTime);
        List<ReviewCardDTO> reviewQueue = new ArrayList<>(reviewStateRepository.findDueCards(
                userId, setId, List.of(ReviewStage.LEARNING, ReviewStage.RELEARNING),
                currentTime, Pageable.unpaged()));

        if (allowance.allows(ReviewStage.REVIEW)) {
            reviewQueue.addAll(reviewStateRepository.findDueCards(
                    userId, setId, List.of(ReviewStage.REVIEW), currentTime,
                    PageRequest.ofSize(Math.toIntExact(allowance.remainingReviews()))));
            reviewQueue.sort(Comparator.comparing(ReviewCardDTO::dueAt).thenComparing(ReviewCardDTO::flashcardId));
        }

        if (allowance.allows(ReviewStage.NEW)) {
            var limit = PageRequest.ofSize(Math.toIntExact(allowance.remainingNewCards()));
            for (Flashcard card : flashcardRepository.findNewCardsForReview(setId, userId, limit)) {
                reviewQueue.add(new ReviewCardDTO(card.getFlashcardId(), card.getTerm(), card.getDefinition(),
                        ReviewStage.NEW, null));
            }
        }

        return reviewQueue;
    }

}
