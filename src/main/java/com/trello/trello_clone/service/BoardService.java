package com.trello.trello_clone.service;

import com.trello.trello_clone.dto.BoardCreateRequest;
import com.trello.trello_clone.dto.BoardUpdateRequest;
import com.trello.trello_clone.exception.ResourceNotFoundException;
import com.trello.trello_clone.model.Board;
import com.trello.trello_clone.model.User;
import com.trello.trello_clone.repository.BoardRepository;
import com.trello.trello_clone.repository.UserRepository;
import com.trello.trello_clone.security.services.UserDetailsImpl;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    public BoardService(BoardRepository boardRepository, UserRepository userRepository) {
        this.boardRepository = boardRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Board> getAllBoardsForCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return boardRepository.findByUserId(userDetails.getId());
    }

    @Transactional(readOnly = true)
    public Board getBoardById(UUID id) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + id));
        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + id + " for current user");
        }
        return board;
    }

    @Transactional
    public Board createBoard(BoardCreateRequest boardCreateRequest) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Board board = new Board(boardCreateRequest.getName(), boardCreateRequest.getDescription(), user);
        return boardRepository.save(board);
    }

    @Transactional
    public Board updateBoard(UUID id, BoardUpdateRequest boardUpdateRequest) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + id));

        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + id + " for current user");
        }

        board.setName(boardUpdateRequest.getName());
        board.setDescription(boardUpdateRequest.getDescription());
        return boardRepository.save(board);
    }

    @Transactional
    public void deleteBoard(UUID id) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id " + id));

        if (!board.getUser().getId().equals(userDetails.getId())) {
            throw new ResourceNotFoundException("Board not found with id " + id + " for current user");
        }
        boardRepository.delete(board);
    }
}
