package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.column.BoardColumn;
import com.dev.rggt.kanban.domain.column.repository.BoardColumnRepository;
import com.dev.rggt.kanban.domain.task.Task;
import com.dev.rggt.kanban.domain.task.dto.*;
import com.dev.rggt.kanban.domain.task.repository.TaskRepository;
import com.dev.rggt.kanban.domain.user.Usuario;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private BoardColumnRepository boardColumnRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/crear/{columnId}")
    @Transactional
    public ResponseEntity<?> crearTask(
            @RequestBody @Valid CreateTaskDTO dto,
            @PathVariable Long columnId,
            @AuthenticationPrincipal Usuario user,
            UriComponentsBuilder uriBuilder
    ) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        BoardColumn column = boardColumnRepository.getReferenceById(columnId);
        Usuario assignedUser = null;
        if (dto.assignedUserId() != null) {
            assignedUser = userRepository.getReferenceById(dto.assignedUserId());
        }

        Task task = new Task();
        task.setTitle(dto.title());
        task.setDescription(dto.description());
        task.setColumn(column);
        task.setAssignedUser(assignedUser);
        
        // Calculate position
        Integer maxPosition = taskRepository.findMaxPositionByColumnId(columnId);
        task.setPosition(maxPosition != null ? maxPosition + 1 : 1);
        
        taskRepository.save(task);

        var uri = uriBuilder
                .path("/tasks/{id}")
                .buildAndExpand(task.getId())
                .toUri();

        return ResponseEntity.created(uri).body(new ViewTaskDTO(task));
    }

    @GetMapping("/columna/{columnId}")
    public ResponseEntity<?> obtenerTareasPorColumna(
            @PathVariable Long columnId,
            @AuthenticationPrincipal Usuario user
    ) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        var tasks = taskRepository.findByColumnIdOrderByPosition(columnId)
                .stream()
                .map(ViewTaskDTO::new)
                .toList();

        if (tasks.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/editar")
    @Transactional
    public ResponseEntity<?> editarTask(
            @RequestBody @Valid ModifTaskDTO dto,
            @AuthenticationPrincipal Usuario user
    ) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        Task task = taskRepository.findById(dto.id()).orElse(null);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }

        task.setTitle(dto.title());
        task.setDescription(dto.description());
        
        if (dto.assignedUserId() != null) {
            Usuario assignedUser = userRepository.getReferenceById(dto.assignedUserId());
            task.setAssignedUser(assignedUser);
        } else {
            task.setAssignedUser(null);
        }

        return ResponseEntity.ok(new ViewTaskDTO(task));
    }

    @DeleteMapping("/eliminar")
    @Transactional
    public ResponseEntity<?> eliminarTask(
            @RequestBody EliminarTaskDTO dto,
            @AuthenticationPrincipal Usuario user
    ) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        Task task = taskRepository.findById(dto.id()).orElse(null);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }

        taskRepository.delete(task);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/actualizar-posicion")
    @Transactional
    public ResponseEntity<?> actualizarPosicionTask(
            @RequestBody UpdatePositionTaskDTO dto,
            @AuthenticationPrincipal Usuario user
    ) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        Task task = taskRepository.findById(dto.id()).orElse(null);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }

        Integer oldPosition = task.getPosition();
        Integer newPosition = dto.position();

        if (newPosition.equals(oldPosition) && task.getColumn().getId().equals(dto.columnId())) {
            return ResponseEntity.noContent().build();
        }

        // If changing column
        if (!task.getColumn().getId().equals(dto.columnId())) {
            BoardColumn newColumn = boardColumnRepository.getReferenceById(dto.columnId());
            task.setColumn(newColumn);
        }

        // If changing position in the same column or different column
        Long columnId = dto.columnId();
        if (newPosition < oldPosition) {
            taskRepository.shiftUp(columnId, newPosition, oldPosition);
        } else if (newPosition > oldPosition) {
            taskRepository.shiftDown(columnId, oldPosition, newPosition);
        }

        task.setPosition(newPosition);
        return ResponseEntity.noContent().build();
    }
}
