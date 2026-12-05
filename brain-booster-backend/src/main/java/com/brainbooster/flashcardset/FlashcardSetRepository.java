package com.brainbooster.flashcardset;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FlashcardSetRepository extends JpaRepository<FlashcardSet, Long> {

    @Query("SELECT fs.user.userId FROM FlashcardSet fs WHERE fs.setId = :setId")
    Optional<Long> findOwnerId(Long setId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT fs FROM FlashcardSet fs WHERE fs.setId = :setId")
    Optional<FlashcardSet> findForEdit(Long setId);

    @Query(value = """
            SELECT request_hash = sha256(:payload) FROM flashcard_set_edit
            WHERE set_id = :setId AND edit_id = :editId
            """, nativeQuery = true)
    Optional<Boolean> matchesRecordedEdit(Long setId, UUID editId, byte[] payload);

    @Modifying
    @Query(value = """
            INSERT INTO flashcard_set_edit (set_id, edit_id, request_hash)
            VALUES (:setId, :editId, sha256(:payload))
            """, nativeQuery = true)
    void recordEdit(Long setId, UUID editId, byte[] payload);

    @Query("SELECT fs FROM FlashcardSet fs JOIN FETCH fs.user WHERE fs.user.userId = :userId")
    List<FlashcardSet> findByUserId(Long userId);

    @Query("SELECT fs FROM FlashcardSet fs JOIN FETCH fs.user u WHERE u.nickname = :nickname")
    List<FlashcardSet> findAllByUserNickname(String nickname);

    @Query("SELECT fs FROM FlashcardSet fs JOIN FETCH fs.user WHERE fs.setId = :setId")
    Optional<FlashcardSet> findByIdWithUser(Long setId);

    @Query("SELECT fs FROM FlashcardSet fs JOIN FETCH fs.user ORDER BY fs.setId")
    List<FlashcardSet> findAllWithUsers();

}
