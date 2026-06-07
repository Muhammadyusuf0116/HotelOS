package com.hotelos.maintenance.repository;

import com.hotelos.maintenance.model.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    List<Technician> findByAvailable(boolean available);
    Optional<Technician> findByName(String name);
}
