package com.dev.rggt.kanban.domain.board;

import com.dev.rggt.kanban.domain.board.dto.CreateBoardDTO;
import com.dev.rggt.kanban.domain.board.dto.ModifBoardDTO;
import com.dev.rggt.kanban.domain.column.BoardColumn;
import com.dev.rggt.kanban.domain.user.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "boards")
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private Usuario owner;

    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoardColumn> columns;

    public Board(CreateBoardDTO c, Usuario u){
        this.name = c.name();
        this.owner = u;
    }


    public void modificarBoard(ModifBoardDTO c){
        if (c.name() != null && !c.name().isBlank()) {
            this.name = c.name();
        }
    }

}
