package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardNumberService cardNumberService;

    @Transactional
    public CardResponse createCard(CardCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Card card = new Card();
        card.setUser(user);
        card.setEncryptedNumber(cardNumberService.encrypt(request.cardNumber()));
        card.setLastFourDigits(cardNumberService.lastFourDigits(request.cardNumber()));
        card.setOwner(request.owner());
        card.setExpirationDate(request.expirationDate());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(request.balance());
        card.setBlockRequested(false);

        return toResponse(cardRepository.save(card));
    }

    @Transactional(readOnly = true)
    public CardResponse getCard(Long id) {
        return toResponse(findCard(id));
    }

    @Transactional(readOnly = true)
    public CardResponse getUserCard(Long id, Long userId) {
        return toResponse(cardRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Card not found")));
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getUserCards(Long userId, String search, CardStatus status, Pageable pageable) {
        return cardRepository.searchUserCards(userId, normalizeSearch(search), status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(String search, CardStatus status, Pageable pageable) {
        return cardRepository.searchCards(normalizeSearch(search), status, pageable).map(this::toResponse);
    }

    @Transactional
    public CardResponse blockCard(Long id) {
        Card card = findCard(id);
        card.setStatus(CardStatus.BLOCKED);
        card.setBlockRequested(false);
        return toResponse(card);
    }

    @Transactional
    public CardResponse activateCard(Long id) {
        Card card = findCard(id);
        card.setStatus(CardStatus.ACTIVE);
        card.setBlockRequested(false);
        return toResponse(card);
    }

    @Transactional
    public void deleteCard(Long id) {
        Card card = findCard(id);
        cardRepository.delete(card);
    }

    @Transactional
    public CardResponse requestBlock(Long id, Long userId) {
        Card card = cardRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        card.setBlockRequested(true);
        return toResponse(card);
    }

    public CardResponse toResponse(Card card) {
        return new CardResponse(
                card.getId(),
                card.getUser().getId(),
                cardNumberService.mask(card.getLastFourDigits()),
                card.getOwner(),
                card.getExpirationDate(),
                card.getStatus(),
                card.getBalance(),
                card.getBlockRequested()
        );
    }

    private Card findCard(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Card not found"));
    }

    private String normalizeSearch(String search) {
        return search == null || search.isBlank() ? null : search.trim();
    }
}
