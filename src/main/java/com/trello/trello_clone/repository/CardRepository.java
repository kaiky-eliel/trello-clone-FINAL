package com.trello.trello_clone.repository;

import com.trello.trello_clone.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, UUID> {
    java.util.List<Card> findByListId(UUID listId);
}
