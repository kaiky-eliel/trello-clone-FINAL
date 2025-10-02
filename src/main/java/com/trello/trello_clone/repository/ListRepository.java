package com.trello.trello_clone.repository;

import com.trello.trello_clone.model.List;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ListRepository extends JpaRepository<List, UUID> {
    java.util.List<List> findByBoardId(UUID boardId);
}
