package com.dev.rggt.kanban.domain.board.dto;

import com.dev.rggt.kanban.domain.board.Board;

public record ViewBoardDTO(
        Long id,
        String name,
        Long ownerId) {
    public ViewBoardDTO(Board b) {
        this(
                b.getId(),
                b.getName(),
                b.getOwner().getId()
        );
    }
}
