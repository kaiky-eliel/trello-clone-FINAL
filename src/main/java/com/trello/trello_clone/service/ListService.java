package com.trello.trello_clone.service;

import com.trello.trello_clone.dto.ListCreateRequest;
import com.trello.trello_clone.dto.ListUpdateRequest;
import com.trello.trello_clone.exception.ResourceNotFoundException;
import com.trello.trello_clone.model.Board;
import com.trello.trello_clone.model.List;
import com.trello.trello_clone.repository.BoardRepository;
import com.trello.trello_clone.repository.ListRepository;
import com.trello.trello_clone.security.services.UserDetailsImpl;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ListService {

    private final ListRepository listRepository;
    private final BoardRepository boardRepository;

    public ListService(ListRepository listRepository, BoardRepository boardRepository) {
        this.listRepository = listRepository;
        this.boardRepository = boardRepository;
    }

    @Transactional(readOnly = true)
    public java.util.List<List> getListsByBoardId(UUID boardId) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + boardId));
        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + boardId + " for current user");
        }
        return listRepository.findByBoardId(boardId);
    }

    @Transactional(readOnly = true)
    public List getListById(UUID boardId, UUID listId) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + boardId));
        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + boardId + " for current user");
        }
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        if (!list.getBoard().getId().equals(boardId)) {
            throw new ResourceNotFoundException("List with id " + listId + " does not belong to board with id " + boardId);
        }
        return list;
    }

    @Transactional
    public List createList(UUID boardId, ListCreateRequest listCreateRequest) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + boardId));
        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + boardId + " for current user");
        }

        List list = new List(listCreateRequest.getName(), listCreateRequest.getPosition(), board);
        return listRepository.save(list);
    }

    @Transactional
    public List updateList(UUID boardId, UUID listId, ListUpdateRequest listUpdateRequest) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + boardId));
        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + boardId + " for current user");
        }
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        if (!list.getBoard().getId().equals(boardId)) {
            throw new ResourceNotFoundException("List with id " + listId + " does not belong to board with id " + boardId);
        }

        list.setName(listUpdateRequest.getName());
        list.setPosition(listUpdateRequest.getPosition());
        return listRepository.save(list);
    }

    @Transactional
    public void deleteList(UUID boardId, UUID listId) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + boardId));
        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + boardId + " for current user");
        }
        List list = listRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found with id " + listId));
        if (!list.getBoard().getId().equals(boardId)) {
            throw new ResourceNotFoundException("List with id " + listId + " does not belong to board with id " + boardId);
        }
        listRepository.delete(list);
    }
}
