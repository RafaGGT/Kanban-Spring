package com.dev.rggt.kanban.domain.column;

import com.dev.rggt.kanban.domain.board.Board;
import com.dev.rggt.kanban.domain.board.dto.ModifBoardDTO;
import com.dev.rggt.kanban.domain.column.dto.CreateColumnDTO;
import com.dev.rggt.kanban.domain.task.Task;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "board_columns")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class BoardColumn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Integer position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id")
    private Board board;

    @OneToMany(mappedBy = "column", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks;

    public BoardColumn(CreateColumnDTO c, Board b) {
        this.name = c.name();
        this.position = c.position();
        this.board = b;
    }

    public void updateName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }
    public void updatePosition(Integer position) {
        if (position != null && position >= 0) {
            this.position = position;
        }
    }
}