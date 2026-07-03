package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Test
    void createsActiveCardWithEncryptedNumberAndMaskedResponse() {
        CardService cardService = new CardService(
                cardRepository,
                userRepository,
                new CardNumberService("test-card-secret-change-me-test-card-secret-change-me")
        );
        User user = new User();
        user.setId(7L);
        CardCreateRequest request = new CardCreateRequest(
                user.getId(),
                "1234567812345678",
                "IVAN IVANOV",
                LocalDate.now().plusYears(2),
                new BigDecimal("100.50")
        );

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
            Card card = invocation.getArgument(0);
            card.setId(15L);
            return card;
        });

        CardResponse response = cardService.createCard(request);

        assertEquals(15L, response.id());
        assertEquals(user.getId(), response.userId());
        assertEquals("**** **** **** 5678", response.maskedNumber());
        assertEquals(CardStatus.ACTIVE, response.status());
        assertFalse(response.blockRequested());

        ArgumentCaptor<Card> cardCaptor = ArgumentCaptor.forClass(Card.class);
        verify(cardRepository).save(cardCaptor.capture());
        Card savedCard = cardCaptor.getValue();
        assertNotEquals(request.cardNumber(), savedCard.getEncryptedNumber());
        assertEquals("5678", savedCard.getLastFourDigits());
    }

    @Test
    void filtersUserCardsBySearchAndStatus() {
        CardService cardService = new CardService(
                cardRepository,
                userRepository,
                new CardNumberService("test-card-secret-change-me-test-card-secret-change-me")
        );

        when(cardRepository.searchUserCards(7L, "Ivan", CardStatus.ACTIVE, PageRequest.of(0, 20)))
                .thenReturn(Page.empty());

        cardService.getUserCards(7L, " Ivan ", CardStatus.ACTIVE, PageRequest.of(0, 20));

        verify(cardRepository).searchUserCards(7L, "Ivan", CardStatus.ACTIVE, PageRequest.of(0, 20));
    }
}
