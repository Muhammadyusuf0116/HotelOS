package com.hotelos.housekeeping.repository;

import com.hotelos.housekeeping.model.Housekeeper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousekeeperRepository extends JpaRepository<Housekeeper, Long> {
    List<Housekeeper> findByAvailable(boolean available);
}
