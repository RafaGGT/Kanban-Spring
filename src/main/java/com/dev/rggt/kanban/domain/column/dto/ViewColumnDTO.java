package com.dev.rggt.kanban.domain.column.dto;

import com.dev.rggt.kanban.domain.column.BoardColumn;

public record ViewColumnDTO(
        Long id,
        String name,
        Integer position,
        Long boardId) {
    public ViewColumnDTO(BoardColumn column) {
        this(
                column.getId(),
                column.getName(),
                column.getPosition(),
                column.getBoard().getId()
        );
    }
}