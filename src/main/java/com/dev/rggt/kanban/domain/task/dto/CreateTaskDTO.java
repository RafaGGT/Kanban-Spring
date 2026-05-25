package com.dev.rggt.kanban.domain.task.dto;

public record CreateTaskDTO(
        String title,
        String description,
        Long columnId,
        Long assignedUserId
) {}