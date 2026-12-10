package com.university.houserental.repository;

import com.university.houserental.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AmenityRepository extends JpaRepository<Amenity, Long> {
    boolean existsByName(String name);
    List<Amenity> findAllByOrderByNameAsc();
}
