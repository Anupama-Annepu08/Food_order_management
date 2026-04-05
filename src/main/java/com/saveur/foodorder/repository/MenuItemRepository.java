package com.saveur.foodorder.repository;

import com.saveur.foodorder.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByAvailableTrue();
    List<MenuItem> findByCategoryAndAvailableTrue(String category);

    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%',:q,'%')) AND m.available = true")
    List<MenuItem> searchByName(@Param("q") String query);

    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "AND (:category IS NULL OR m.category = :category) AND m.available = true")
    List<MenuItem> searchByNameAndCategory(@Param("q") String query, @Param("category") String category);

    List<MenuItem> findAllByOrderByCategoryAsc();
}
