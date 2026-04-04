package com.minimarketplace.repository;

import com.minimarketplace.entity.Role;
import com.minimarketplace.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Role entity.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Find role by name.
     */
    Optional<Role> findByName(RoleName name);

    /**
     * Check if role exists by name.
     */
    boolean existsByName(RoleName name);
}
