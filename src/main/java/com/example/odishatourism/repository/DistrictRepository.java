package com.example.odishatourism.repository;

import com.example.odishatourism.model.District;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistrictRepository extends JpaRepository<District, Long> {
    District findByName(String name);
}
