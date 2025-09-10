package com.ecom.repository;

import com.ecom.domain.SupportAgent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SupportAgent entity.
 */
@Repository
public interface SupportAgentRepository extends JpaRepository<SupportAgent, Long>, JpaSpecificationExecutor<SupportAgent> {
    @Query("select supportAgent from SupportAgent supportAgent where supportAgent.createdBy.login = ?#{principal.username}")
    List<SupportAgent> findByCreatedByIsCurrentUser();

    @Query("select supportAgent from SupportAgent supportAgent where supportAgent.modifiedBy.login = ?#{principal.username}")
    List<SupportAgent> findByModifiedByIsCurrentUser();

    default Optional<SupportAgent> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<SupportAgent> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<SupportAgent> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select distinct supportAgent from SupportAgent supportAgent left join fetch supportAgent.user",
        countQuery = "select count(distinct supportAgent) from SupportAgent supportAgent"
    )
    Page<SupportAgent> findAllWithToOneRelationships(Pageable pageable);

    @Query("select distinct supportAgent from SupportAgent supportAgent left join fetch supportAgent.user")
    List<SupportAgent> findAllWithToOneRelationships();

    @Query("select supportAgent from SupportAgent supportAgent left join fetch supportAgent.user where supportAgent.id =:id")
    Optional<SupportAgent> findOneWithToOneRelationships(@Param("id") Long id);
}
