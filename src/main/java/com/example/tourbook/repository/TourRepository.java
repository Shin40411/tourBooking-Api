package com.example.tourbook.repository;

import com.example.tourbook.entity.Tour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TourRepository extends JpaRepository<Tour, Long> {

    List<Tour> findByLocations_NameContainingIgnoreCase(String name);

    @Query("SELECT t FROM Tour t JOIN t.locations l WHERE LOWER(l.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Tour> searchByLocationName(@Param("keyword") String keyword);

    @Query("SELECT COUNT(t) > 0 FROM Tour t JOIN t.locations l WHERE l.id = :locationId")
    boolean existsByLocationId(@Param("locationId") Long locationId);
}
