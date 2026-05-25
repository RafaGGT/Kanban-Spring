package com.dev.rggt.kanban.domain.board.repository;
import com.dev.rggt.kanban.domain.board.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface BoardRepository extends JpaRepository<Board, Long> {

    List<Board> findByOwnerId(Long ownerId);

    Board findByIdAndOwnerId(Long id, Long ownerId);

}