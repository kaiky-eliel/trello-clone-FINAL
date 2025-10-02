package com.trello.trello_clone.repository;

import com.trello.trello_clone.model.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BoardRepository extends JpaRepository<Board, UUID> {
    List<Board> findByUserId(UUID userId);
}
