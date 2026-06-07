package com.hotelos.reception.repository;

import com.hotelos.reception.model.Room;
import com.hotelos.reception.model.RoomStatus;
import com.hotelos.reception.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room> findByTypeAndStatus(RoomType type, RoomStatus status);
}
