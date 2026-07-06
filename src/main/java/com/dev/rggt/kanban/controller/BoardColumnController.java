package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.board.Board;
import com.dev.rggt.kanban.domain.board.repository.BoardRepository;
import com.dev.rggt.kanban.domain.column.BoardColumn;
import com.dev.rggt.kanban.domain.column.dto.*;
import com.dev.rggt.kanban.domain.column.repository.BoardColumnRepository;
import com.dev.rggt.kanban.domain.user.Usuario;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/columns")
public class BoardColumnController {

    @Autowired
    private BoardColumnRepository boardColumnRepository;

    @Autowired
    private BoardRepository boardRepository;

    @PostMapping("/crear/{boardId}")
    @Transactional
    public ResponseEntity<?> crearColumn(
            @RequestBody CreateColumnDTO dto,
            @PathVariable Long boardId,
            @AuthenticationPrincipal Usuario user,
            UriComponentsBuilder uriBuilder
    ) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        Board board = boardRepository.getReferenceById(boardId);

        BoardColumn column = new BoardColumn(dto, board);
        boardColumnRepository.save(column);

        var uri = uriBuilder
                .path("/columns/{id}")
                .buildAndExpand(column.getId())
                .toUri();

        return ResponseEntity.created(uri).build();
    }

    @GetMapping("/board/{boardId}")
    public ResponseEntity<?> obtenerColumnasPorBoard(
            @PathVariable Long boardId,
            @AuthenticationPrincipal Usuario user) {
        if (user == null) return ResponseEntity.status(401).build();

        var columns = boardColumnRepository.findByBoardIdOrderByPosition(boardId)
                .stream()
                .map(ViewColumnDTO::new)
                .toList();

        if (columns.isEmpty()) return ResponseEntity.noContent().build();

        return ResponseEntity.ok(columns);
    }

    @DeleteMapping("/eliminar")
    @Transactional
    public ResponseEntity<?> eliminarColumn(
            @RequestBody EliminarColumnDTO dto,
            @AuthenticationPrincipal Usuario user
    ) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        var column = boardColumnRepository.findByIdAndUser(dto.id(), user.getId());
        if (column.isEmpty()){
            return ResponseEntity.status(404).build();
        }
        boardColumnRepository.delete(column.get());
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/actualizar-nombre")
    @Transactional
    public ResponseEntity<?> actualizarNombre(
            @RequestBody UpdateNameColumnDTO dto,
            @AuthenticationPrincipal Usuario user
    ) {
        if (user == null) return ResponseEntity.status(401).build();

        var column = boardColumnRepository.findByIdAndUser(dto.id(), user.getId());
        if (column.isEmpty()) return ResponseEntity.notFound().build();

        column.get().updateName(dto.name());

        return ResponseEntity.noContent().build();
    }
    @PutMapping("/actualizar-posicion")
    @Transactional
    public ResponseEntity<?> actualizarPosicion(
            @RequestBody ModifColumnDTO dto,
            @AuthenticationPrincipal Usuario user
    ) {
        if (user == null) return ResponseEntity.status(401).build();

        var columnOpt = boardColumnRepository.findByIdAndUser(dto.id(), user.getId());
        if (columnOpt.isEmpty()) return ResponseEntity.notFound().build();

        BoardColumn column = columnOpt.get();

        int oldPos = column.getPosition();
        int newPos = dto.position();

        if (newPos == oldPos) return ResponseEntity.noContent().build();

        Long boardId = column.getBoard().getId();

        if (newPos < oldPos) {
            boardColumnRepository.shiftUp(boardId, newPos, oldPos);
        } else {
            boardColumnRepository.shiftDown(boardId, newPos, oldPos);
        }

        column.updatePosition(newPos);

        return ResponseEntity.noContent().build();
    }   
}
