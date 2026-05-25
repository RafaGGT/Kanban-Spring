package com.dev.rggt.kanban.domain.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriaPromptDTO {

    @NotNull
    private Long taskId;

    @NotBlank
    private String prompt;

    // Opcional: cuántas historias generar
    private Integer count = 1;

}
