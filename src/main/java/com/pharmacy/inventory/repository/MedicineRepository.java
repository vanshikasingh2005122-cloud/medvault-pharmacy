package com.pharmacy.inventory.repository;

import com.pharmacy.inventory.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    @Query("""
            SELECT m FROM Medicine m
            WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(m.manufacturer) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(m.category) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(m.batchNumber) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    List<Medicine> search(@Param("query") String query);
}
