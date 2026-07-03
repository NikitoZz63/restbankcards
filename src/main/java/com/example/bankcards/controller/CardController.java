package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.security.AuthenticatedUser;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping("/api/admin/cards")
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse createCard(@Valid @RequestBody CardCreateRequest request) {
        return cardService.createCard(request);
    }

    @GetMapping("/api/admin/cards")
    public Page<CardResponse> getAllCards(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CardStatus status,
            Pageable pageable
    ) {
        return cardService.getAllCards(search, status, pageable);
    }

    @GetMapping("/api/admin/cards/{id}")
    public CardResponse getCard(@PathVariable Long id) {
        return cardService.getCard(id);
    }

    @PatchMapping("/api/admin/cards/{id}/block")
    public CardResponse blockCard(@PathVariable Long id) {
        return cardService.blockCard(id);
    }

    @PatchMapping("/api/admin/cards/{id}/activate")
    public CardResponse activateCard(@PathVariable Long id) {
        return cardService.activateCard(id);
    }

    @DeleteMapping("/api/admin/cards/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
    }

    @GetMapping("/api/users/me/cards")
    public Page<CardResponse> getUserCards(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CardStatus status,
            Pageable pageable
    ) {
        return cardService.getUserCards(user.id(), search, status, pageable);
    }

    @GetMapping("/api/users/me/cards/{cardId}")
    public CardResponse getUserCard(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long cardId) {
        return cardService.getUserCard(cardId, user.id());
    }

    @PostMapping("/api/users/me/cards/{cardId}/block-request")
    public CardResponse requestBlock(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long cardId) {
        return cardService.requestBlock(cardId, user.id());
    }
}
