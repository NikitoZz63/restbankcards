package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenOperationException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;

    @Transactional
    public TransferResponse transfer(Long userId, TransferRequest request) {
        if (request.fromCardId().equals(request.toCardId())) {
            throw new BadRequestException("Cannot transfer money to the same card");
        }
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Transfer amount must be positive");
        }

        Card fromCard = findCardForUpdate(request.fromCardId());
        Card toCard = findCardForUpdate(request.toCardId());

        checkOwner(fromCard, userId);
        checkOwner(toCard, userId);
        checkActive(fromCard);
        checkActive(toCard);

        if (fromCard.getBalance().compareTo(request.amount()) < 0) {
            throw new BadRequestException("Not enough money on card");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(request.amount()));
        toCard.setBalance(toCard.getBalance().add(request.amount()));

        Transfer transfer = new Transfer();
        transfer.setFromCard(fromCard);
        transfer.setToCard(toCard);
        transfer.setAmount(request.amount());

        return toResponse(transferRepository.save(transfer));
    }

    private Card findCardForUpdate(Long cardId) {
        return cardRepository.findByIdForUpdate(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
    }

    private void checkOwner(Card card, Long userId) {
        if (!card.getUser().getId().equals(userId)) {
            throw new ForbiddenOperationException("Card belongs to another user");
        }
    }

    private void checkActive(Card card) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BadRequestException("Card is not active");
        }
    }

    private TransferResponse toResponse(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getFromCard().getId(),
                transfer.getToCard().getId(),
                transfer.getAmount(),
                transfer.getCreatedAt()
        );
    }
}
