package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.board.Board;
import com.dev.rggt.kanban.domain.board.dto.CreateBoardDTO;
import com.dev.rggt.kanban.domain.board.dto.ModifBoardDTO;
import com.dev.rggt.kanban.domain.board.dto.ViewBoardDTO;
import com.dev.rggt.kanban.domain.board.repository.BoardRepository;

import com.dev.rggt.kanban.domain.user.Usuario;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/boards")
public class BoardController {

    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/crear")
    @Transactional
    public ResponseEntity<?> crearBoard(
            @RequestBody @Valid CreateBoardDTO dto,
            @AuthenticationPrincipal Usuario user,
            UriComponentsBuilder uriBuilder){
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        Board board = new Board(dto, user);
        boardRepository.save(board);

        var uri = uriBuilder
                .path("/boards/{id}")
                .buildAndExpand(board.getId())
                .toUri();

        return ResponseEntity.created(uri).build();
    };

    @GetMapping("/ver")
    public ResponseEntity<List<ViewBoardDTO>> mostrarBoards(
            @AuthenticationPrincipal Usuario user) {

        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        List<ViewBoardDTO> response = boardRepository.findByOwnerId(user.getId())
                .stream()
                .map(ViewBoardDTO::new)
                .toList();

        if (response.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/editar")
    @Transactional
    public ResponseEntity<?> editarBoard(
            @RequestBody @Valid ModifBoardDTO dto,
            @AuthenticationPrincipal Usuario user) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        Board board = boardRepository.findByIdAndOwnerId(dto.id(), user.getId());
        board.modificarBoard(dto);
        return ResponseEntity.ok().build();
    }
    @DeleteMapping
    @Transactional
    public ResponseEntity<?> eliminarBoard(
            @RequestParam Long id,
            @AuthenticationPrincipal Usuario user) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        Board board = boardRepository.findByIdAndOwnerId(id, user.getId());
        if (board == null) {
            return ResponseEntity.notFound().build();
        }
        boardRepository.delete(board);
        return ResponseEntity.ok().build();
    }
}