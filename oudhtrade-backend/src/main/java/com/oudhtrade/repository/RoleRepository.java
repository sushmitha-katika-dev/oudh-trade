package com.oudhtrade.repository;

import com.oudhtrade.entity.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    List<Role> findAllByOrderByDisplayOrderAscNameAsc();
    Optional<Role> findByNameIgnoreCase(String name);
}
