package com.dev.rggt.kanban.domain.task.repository;

import com.dev.rggt.kanban.domain.task.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
    SELECT MAX(t.position) FROM Task t
    WHERE t.column.id = :columnId
""")
    Integer findMaxPositionByColumnId(Long columnId);

    @Query("""
    SELECT t FROM Task t
    WHERE t.column.id = :columnId
    ORDER BY t.position ASC
""")
    List<Task> findByColumnIdOrderByPosition(Long columnId);

    @Modifying
    @Query("""
UPDATE Task t
SET t.position = t.position + 1
WHERE t.column.id = :columnId
AND t.position >= :newPos
AND t.position < :oldPos
""")
    void shiftUp(Long columnId, int newPos, int oldPos);

    @Modifying
    @Query("""
UPDATE Task t
SET t.position = t.position - 1
WHERE t.column.id = :columnId
AND t.position <= :newPos
AND t.position > :oldPos
""")
    void shiftDown(Long columnId, int newPos, int oldPos);
}