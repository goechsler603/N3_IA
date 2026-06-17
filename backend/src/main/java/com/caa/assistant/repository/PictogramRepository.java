package com.caa.assistant.repository;

import com.caa.assistant.model.Pictogram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PictogramRepository extends JpaRepository<Pictogram, Long> {
    List<Pictogram> findByCategory(String category);
    List<Pictogram> findByNameContainingIgnoreCase(String name);
    List<Pictogram> findAllByOrderByUsageCountDesc();
}
