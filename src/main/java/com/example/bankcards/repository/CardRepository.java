package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    @Query("""
            select c from Card c
            where (coalesce(:search, '') = ''
                or lower(c.owner) like concat('%', lower(coalesce(:search, '')), '%')
                or c.lastFourDigits like concat('%', coalesce(:search, ''), '%'))
            and (:status is null or c.status = :status)
            """)
    Page<Card> searchCards(
            @Param("search") String search,
            @Param("status") CardStatus status,
            Pageable pageable
    );

    @Query("""
            select c from Card c
            where c.user.id = :userId
            and (coalesce(:search, '') = ''
                or lower(c.owner) like concat('%', lower(coalesce(:search, '')), '%')
                or c.lastFourDigits like concat('%', coalesce(:search, ''), '%'))
            and (:status is null or c.status = :status)
            """)
    Page<Card> searchUserCards(
            @Param("userId") Long userId,
            @Param("search") String search,
            @Param("status") CardStatus status,
            Pageable pageable
    );

    Optional<Card> findByIdAndUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Card c where c.id = :id")
    Optional<Card> findByIdForUpdate(@Param("id") Long id);
}
