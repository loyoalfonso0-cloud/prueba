package com.de.escritorio.escritorio.repository;

import com.de.escritorio.escritorio.model.Role;
import com.de.escritorio.escritorio.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
