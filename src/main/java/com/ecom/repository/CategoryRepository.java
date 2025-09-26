package com.ecom.repository;

import com.ecom.domain.Category;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Category entity.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {
    @Query("select category from Category category where category.createdBy.login = ?#{principal.username}")
    List<Category> findByCreatedByIsCurrentUser();

    @Query("select category from Category category where category.modifiedBy.login = ?#{principal.username}")
    List<Category> findByModifiedByIsCurrentUser();

    boolean existsByNameIgnoreCase(String name);

    @Query(
        value = "SELECT c FROM Category c LEFT JOIN FETCH c.parent LEFT JOIN FETCH c.createdBy LEFT JOIN FETCH c.modifiedBy",
        countQuery = "SELECT count(c) FROM Category c"
    )
    Page<Category> findAllWithDetails(Pageable pageable);
}
