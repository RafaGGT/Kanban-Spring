package com.dev.rggt.kanban.domain.task.dto;

import com.dev.rggt.kanban.domain.task.Task;

public record ViewTaskDTO(
        Long id,
        String title,
        String description,
        Integer position,
        Long columnId,
        Long assignedUserId) {
    public ViewTaskDTO(Task task) {
        this(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPosition(),
                task.getColumn() != null ? task.getColumn().getId() : null,
                task.getAssignedUser() != null ? task.getAssignedUser().getId() : null
        );
    }
}
