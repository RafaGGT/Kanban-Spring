package com.dev.rggt.kanban.domain.column.dto;

public record CreateColumnDTO(
        String name,
        Integer position
) {}