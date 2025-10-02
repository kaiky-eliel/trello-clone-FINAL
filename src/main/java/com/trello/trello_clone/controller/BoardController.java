package com.trello.trello_clone.controller;

import com.trello.trello_clone.dto.BoardCreateRequest;
import com.trello.trello_clone.dto.BoardUpdateRequest;
import com.trello.trello_clone.model.Board;
import com.trello.trello_clone.service.BoardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/boards")
public class BoardController {

    private final BoardService boardService;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    @GetMapping
    public ResponseEntity<List<Board>> getAllBoardsForCurrentUser() {
        List<Board> boards = boardService.getAllBoardsForCurrentUser();
        return ResponseEntity.ok(boards);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Board> getBoardById(@PathVariable UUID id) {
        Board board = boardService.getBoardById(id);
        return ResponseEntity.ok(board);
    }

    @PostMapping
    public ResponseEntity<Board> createBoard(@Valid @RequestBody BoardCreateRequest boardCreateRequest) {
        Board createdBoard = boardService.createBoard(boardCreateRequest);
        return new ResponseEntity<>(createdBoard, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Board> updateBoard(@PathVariable UUID id, @Valid @RequestBody BoardUpdateRequest boardUpdateRequest) {
        Board updatedBoard = boardService.updateBoard(id, boardUpdateRequest);
        return ResponseEntity.ok(updatedBoard);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable UUID id) {
        boardService.deleteBoard(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
