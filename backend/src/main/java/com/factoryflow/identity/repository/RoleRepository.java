package com.factoryflow.identity.repository;

import com.factoryflow.identity.entity.Role;
import com.factoryflow.identity.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(RoleName name);
}