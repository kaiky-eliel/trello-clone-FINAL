package com.trello.trello_clone.service;

import com.trello.trello_clone.dto.CardCreateRequest;
import com.trello.trello_clone.dto.CardUpdateRequest;
import com.trello.trello_clone.exception.ResourceNotFoundException;
import com.trello.trello_clone.model.Card;
import com.trello.trello_clone.model.List;
import com.trello.trello_clone.repository.CardRepository;
import com.trello.trello_clone.repository.ListRepository;
import com.trello.trello_clone.security.services.UserDetailsImpl;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final ListRepository listRepository;

    public CardService(CardRepository cardRepository, ListRepository listRepository) {
        this.cardRepository = cardRepository;
        this.listRepository = listRepository;
    }

    @Transactional(readOnly = true)
    public java.util.List<Card> getCardsByListId(UUID listId) {
        // Security check: Ensure the list belongs to a board owned by the current user
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!list.getBoard().getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("List not found with id " + listId + " for current user");
        }
        return cardRepository.findByListId(listId);
    }

    @Transactional(readOnly = true)
    public Card getCardById(UUID listId, UUID cardId) {
        // Security check: Ensure the list belongs to a board owned by the current user
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!list.getBoard().getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("List not found with id " + listId + " for current user");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id " + cardId));
        if (!card.getList().getId().equals(listId)) {
            throw new ResourceNotFoundException("Card with id " + cardId + " does not belong to list with id " + listId);
        }
        return card;
    }

    @Transactional
    public Card createCard(UUID listId, CardCreateRequest cardCreateRequest) {
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!list.getBoard().getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("List not found with id " + listId + " for current user");
        }

        Card card = new Card(cardCreateRequest.getTitle(), cardCreateRequest.getDescription(), cardCreateRequest.getStatus(), cardCreateRequest.getPosition(), list);
        return cardRepository.save(card);
    }

    @Transactional
    public Card updateCard(UUID listId, UUID cardId, CardUpdateRequest cardUpdateRequest) {
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!list.getBoard().getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("List not found with id " + listId + " for current user");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id " + cardId));
        if (!card.getList().getId().equals(listId)) {
            throw new ResourceNotFoundException("Card with id " + cardId + " does not belong to list with id " + listId);
        }

        card.setTitle(cardUpdateRequest.getTitle());
        card.setDescription(cardUpdateRequest.getDescription());
        card.setStatus(cardUpdateRequest.getStatus());
        card.setPosition(cardUpdateRequest.getPosition());
        return cardRepository.save(card);
    }

    @Transactional
    public void deleteCard(UUID listId, UUID cardId) {
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!list.getBoard().getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("List not found with id " + listId + " for current user");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id " + cardId));
        if (!card.getList().getId().equals(listId)) {
            throw new ResourceNotFoundException("Card with id " + cardId + " does not belong to list with id " + listId);
        }
        cardRepository.delete(card);
    }

    @Transactional
    public Card moveCard(UUID cardId, UUID targetListId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id " + cardId));
        List targetList = listRepository.findById(targetListId)
                .orElseThrow(() -> new ResourceNotFoundException("Target list not found with id " + targetListId));

        // Security check for both source and target lists/boards
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!card.getList().getBoard().getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Card not found for current user");
        }
        if (!targetList.getBoard().getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Target list not found for current user");
        }

        card.setList(targetList);
        return cardRepository.save(card);
    }
}
