package com.ecom.repository;

import com.ecom.domain.Category;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Category entity.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    @Query("select category from Category category where category.createdBy.login = ?#{principal.username}")
    List<Category> findByCreatedByIsCurrentUser();

    @Query("select category from Category category where category.modifiedBy.login = ?#{principal.username}")
    List<Category> findByModifiedByIsCurrentUser();

    boolean existsByNameIgnoreCase(String name);
}
