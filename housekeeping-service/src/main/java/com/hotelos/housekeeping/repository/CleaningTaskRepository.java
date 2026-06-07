package com.hotelos.housekeeping.repository;

import com.hotelos.housekeeping.model.CleaningTask;
import com.hotelos.housekeeping.model.RoomCleaningStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CleaningTaskRepository extends JpaRepository<CleaningTask, Long> {
    Optional<CleaningTask> findByRoomIdAndStatusNot(Long roomId, RoomCleaningStatus status);
    List<CleaningTask> findByStatus(RoomCleaningStatus status);
}
