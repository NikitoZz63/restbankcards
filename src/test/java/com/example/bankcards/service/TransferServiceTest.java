package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private TransferService transferService;

    @Test
    void transfersMoneyBetweenUserCards() {
        Card fromCard = card(1L, "100.00");
        Card toCard = card(2L, "10.00");
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("25.00"));

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(toCard));
        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> {
            Transfer transfer = invocation.getArgument(0);
            transfer.setId(9L);
            transfer.setCreatedAt(LocalDateTime.of(2026, 1, 1, 10, 0));
            return transfer;
        });

        TransferResponse response = transferService.transfer(5L, request);

        assertEquals(new BigDecimal("75.00"), fromCard.getBalance());
        assertEquals(new BigDecimal("35.00"), toCard.getBalance());
        assertEquals(9L, response.id());
        assertEquals(1L, response.fromCardId());
        assertEquals(2L, response.toCardId());
    }

    @Test
    void rejectsTransferWhenBalanceIsTooLow() {
        Card fromCard = card(1L, "10.00");
        Card toCard = card(2L, "10.00");
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("25.00"));

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transfer(5L, request));
        verify(transferRepository, never()).save(any(Transfer.class));
    }

    private Card card(Long cardId, String balance) {
        User user = new User();
        user.setId(5L);

        Card card = new Card();
        card.setId(cardId);
        card.setUser(user);
        card.setEncryptedNumber("encrypted");
        card.setLastFourDigits("1234");
        card.setOwner("IVAN IVANOV");
        card.setExpirationDate(LocalDate.now().plusYears(1));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(new BigDecimal(balance));
        card.setBlockRequested(false);
        return card;
    }
}
