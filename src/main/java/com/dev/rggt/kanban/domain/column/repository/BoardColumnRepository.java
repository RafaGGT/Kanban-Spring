package com.dev.rggt.kanban.domain.column.repository;

import com.dev.rggt.kanban.domain.column.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {

    List<BoardColumn> findByBoardIdOrderByPosition(Long boardId);

    @Query("""
    SELECT c FROM BoardColumn c
    WHERE c.id = :columnId
    AND c.board.owner.id = :userId
""")
    Optional<BoardColumn> findByIdAndUser(Long columnId, Long userId);

    @Modifying
    @Query("""
UPDATE BoardColumn c
SET c.position = c.position + 1
WHERE c.board.id = :boardId
AND c.position >= :newPos
AND c.position < :oldPos
""")
    void shiftUp(Long boardId, int newPos, int oldPos);

    @Modifying
    @Query("""
UPDATE BoardColumn c
SET c.position = c.position - 1
WHERE c.board.id = :boardId
AND c.position <= :newPos
AND c.position > :oldPos
""")
    void shiftDown(Long boardId, int newPos, int oldPos);
}