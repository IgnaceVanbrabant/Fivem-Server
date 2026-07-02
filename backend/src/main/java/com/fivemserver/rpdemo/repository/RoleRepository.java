package com.fivemserver.rpdemo.repository;

import com.fivemserver.rpdemo.domain.Role;
import com.fivemserver.rpdemo.domain.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
