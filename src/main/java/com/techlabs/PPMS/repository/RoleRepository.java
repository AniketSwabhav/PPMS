package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.Role;
import com.techlabs.PPMS.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByRoleType(RoleType roleType);
}
