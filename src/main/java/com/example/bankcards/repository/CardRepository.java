package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CardRepository extends JpaRepository<Card, Long> {
    Page<Card> findByOwnerId(Long ownerId, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.owner.id = :ownerId AND c.cardNumber = :cardNumber")
    Page<Card> findByOwnerIdAndCardNumber(@Param("ownerId") Long ownerId, @Param("cardNumber") Long cardNumber, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.owner.id = :ownerId AND c.status = :status")
    Page<Card> findByOwnerIdAndStatus(@Param("ownerId") Long ownerId, @Param("status") StatusCard status, Pageable pageable);
}
