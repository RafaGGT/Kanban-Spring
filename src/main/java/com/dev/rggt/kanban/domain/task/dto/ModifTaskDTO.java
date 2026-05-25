package com.dev.rggt.kanban.domain.task.dto;

public record ModifTaskDTO(
        Long id,
        String title,
        String description,
        Long assignedUserId
) {
}
