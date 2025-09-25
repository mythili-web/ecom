package com.ecom.repository;

import com.ecom.domain.User;
import com.ecom.service.dto.VendorUserDTO;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the {@link User} entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    String USERS_BY_LOGIN_CACHE = "usersByLogin";

    String USERS_BY_EMAIL_CACHE = "usersByEmail";
    Optional<User> findOneByActivationKey(String activationKey);
    List<User> findAllByActivatedIsFalseAndActivationKeyIsNotNullAndCreatedDateBefore(Instant dateTime);
    Optional<User> findOneByResetKey(String resetKey);
    Optional<User> findOneByEmailIgnoreCase(String email);
    Optional<User> findOneByLogin(String login);

    @EntityGraph(attributePaths = "authorities")
    @Cacheable(cacheNames = USERS_BY_LOGIN_CACHE)
    Optional<User> findOneWithAuthoritiesByLogin(String login);

    @EntityGraph(attributePaths = "authorities")
    @Cacheable(cacheNames = USERS_BY_EMAIL_CACHE)
    Optional<User> findOneWithAuthoritiesByEmailIgnoreCase(String email);

    Page<User> findAllByIdNotNullAndActivatedIsTrue(Pageable pageable);

    @Query(
        "SELECT new com.ecom.service.dto.VendorUserDTO(u.id, v.name, v.companyName, v.email, v.phone, v.isActive, v.joinedDate, v.lastActiveDate) " +
        "FROM UserProfile up " +
        "JOIN up.user u " +
        "JOIN up.userRoles ur " +
        "JOIN ur.role r " +
        "JOIN Vendor v ON v.userProfile = up " +
        "WHERE u.activated = false " +
        "AND up.isActive = false " +
        "AND ur.isActive = false " +
        "AND r.code = 'VENDOR' " +
        "AND v.isActive = false " +
        "AND v.isVerified = false " +
        "AND v.lastActiveDate IS NULL " +
        "ORDER BY u.createdDate ASC"
    )
    Page<VendorUserDTO> findVendorRoleRequests(Pageable pageable);

    @Query(
        "SELECT new com.ecom.service.dto.VendorUserDTO(u.id, v.name, v.companyName, v.email, v.phone, v.isActive, v.joinedDate, v.lastActiveDate) " +
        "FROM UserProfile up " +
        "JOIN up.user u " +
        "JOIN up.userRoles ur " +
        "JOIN ur.role r " +
        "JOIN Vendor v ON v.userProfile = up " +
        "WHERE u.activated = true " +
        "AND up.isActive = true " +
        "AND ur.isActive = true " +
        "AND r.code = 'VENDOR' " +
        "AND v.isActive = true " +
        "AND v.isVerified = true " +
        "ORDER BY u.createdDate DESC"
    )
    Page<VendorUserDTO> findApprovedVendors(Pageable pageable);

    @Query(
        "SELECT new com.ecom.service.dto.VendorUserDTO(u.id, v.name, v.companyName, v.email, v.phone, v.isActive, v.joinedDate, v.lastActiveDate) " +
        "FROM UserProfile up " +
        "JOIN up.user u " +
        "JOIN up.userRoles ur " +
        "JOIN ur.role r " +
        "JOIN Vendor v ON v.userProfile = up " +
        "WHERE u.activated = false " +
        "AND up.isActive = false " +
        "AND ur.isActive = false " +
        "AND r.code = 'VENDOR' " +
        "AND v.isActive = false " +
        "AND v.isVerified = false " +
        "AND v.lastActiveDate IS NOT NULL " +
        "ORDER BY u.createdDate DESC"
    )
    Page<VendorUserDTO> findInactiveVendors(Pageable pageable);

    Optional<User> findByIdAndActivatedIsFalse(Long id);
}
