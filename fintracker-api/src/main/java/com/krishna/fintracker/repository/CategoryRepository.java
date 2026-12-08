package com.krishna.fintracker.repository;

import com.krishna.fintracker.entity.Category;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCategoryId(String categoryId);

    /** Returns all default categories plus the user's custom categories. */
    @Query("""
        SELECT c FROM Category c
        WHERE c.isDefault = true
           OR c.user = :user
        ORDER BY c.isDefault DESC, c.name ASC
        """)
    List<Category> findAllForUser(@Param("user") User user);

    @Query("""
        SELECT c FROM Category c
        WHERE (c.isDefault = true OR c.user = :user)
          AND c.type = :type
        ORDER BY c.isDefault DESC, c.name ASC
        """)
    List<Category> findAllForUserAndType(@Param("user") User user, @Param("type") TransactionType type);

    boolean existsByNameIgnoreCaseAndUser(String name, User user);

    boolean existsByNameIgnoreCaseAndIsDefaultTrue(String name);

    List<Category> findByIsDefaultTrue();
}
