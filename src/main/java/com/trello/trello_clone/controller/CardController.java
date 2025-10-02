package com.trello.trello_clone.controller;

import com.trello.trello_clone.dto.CardCreateRequest;
import com.trello.trello_clone.dto.CardUpdateRequest;
import com.trello.trello_clone.model.Card;
import com.trello.trello_clone.service.CardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/lists/{listId}/cards")
    public ResponseEntity<List<Card>> getCardsByListId(@PathVariable UUID listId) {
        List<Card> cards = cardService.getCardsByListId(listId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/lists/{listId}/cards/{cardId}")
    public ResponseEntity<Card> getCardById(@PathVariable UUID listId, @PathVariable UUID cardId) {
        Card card = cardService.getCardById(listId, cardId);
        return ResponseEntity.ok(card);
    }

    @PostMapping("/lists/{listId}/cards")
    public ResponseEntity<Card> createCard(@PathVariable UUID listId, @Valid @RequestBody CardCreateRequest cardCreateRequest) {
        Card createdCard = cardService.createCard(listId, cardCreateRequest);
        return new ResponseEntity<>(createdCard, HttpStatus.CREATED);
    }

    @PutMapping("/lists/{listId}/cards/{cardId}")
    public ResponseEntity<Card> updateCard(@PathVariable UUID listId, @PathVariable UUID cardId, @Valid @RequestBody CardUpdateRequest cardUpdateRequest) {
        Card updatedCard = cardService.updateCard(listId, cardId, cardUpdateRequest);
        return ResponseEntity.ok(updatedCard);
    }

    @DeleteMapping("/lists/{listId}/cards/{cardId}")
    public ResponseEntity<Void> deleteCard(@PathVariable UUID listId, @PathVariable UUID cardId) {
        cardService.deleteCard(listId, cardId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/cards/{cardId}/move")
    public ResponseEntity<Card> moveCard(@PathVariable UUID cardId, @RequestParam UUID targetListId) {
        Card movedCard = cardService.moveCard(cardId, targetListId);
        return ResponseEntity.ok(movedCard);
    }
}
