package com.redwoodrp.api.repository;

import com.redwoodrp.api.domain.Role;
import com.redwoodrp.api.domain.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
