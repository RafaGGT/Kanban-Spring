package com.dev.rggt.kanban.domain.task.dto;

public record UpdatePositionTaskDTO(
        Long id,
        Integer position,
        Long columnId
) {
}
