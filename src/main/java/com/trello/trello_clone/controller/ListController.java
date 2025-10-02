package com.trello.trello_clone.controller;

import com.trello.trello_clone.dto.ListCreateRequest;
import com.trello.trello_clone.dto.ListUpdateRequest;
import com.trello.trello_clone.model.List;
import com.trello.trello_clone.service.ListService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/boards/{boardId}/lists")
public class ListController {

    private final ListService listService;

    public ListController(ListService listService) {
        this.listService = listService;
    }

    @GetMapping
    public ResponseEntity<java.util.List<List>> getListsByBoardId(@PathVariable UUID boardId) {
        java.util.List<List> lists = listService.getListsByBoardId(boardId);
        return ResponseEntity.ok(lists);
    }

    @GetMapping("/{listId}")
    public ResponseEntity<List> getListById(@PathVariable UUID boardId, @PathVariable UUID listId) {
        List list = listService.getListById(boardId, listId);
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<List> createList(@PathVariable UUID boardId, @Valid @RequestBody ListCreateRequest listCreateRequest) {
        List createdList = listService.createList(boardId, listCreateRequest);
        return new ResponseEntity<>(createdList, HttpStatus.CREATED);
    }

    @PutMapping("/{listId}")
    public ResponseEntity<List> updateList(@PathVariable UUID boardId, @PathVariable UUID listId, @Valid @RequestBody ListUpdateRequest listUpdateRequest) {
        List updatedList = listService.updateList(boardId, listId, listUpdateRequest);
        return ResponseEntity.ok(updatedList);
    }

    @DeleteMapping("/{listId}")
    public ResponseEntity<Void> deleteList(@PathVariable UUID boardId, @PathVariable UUID listId) {
        listService.deleteList(boardId, listId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
