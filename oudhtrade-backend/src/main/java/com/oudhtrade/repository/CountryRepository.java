package com.oudhtrade.repository;

import com.oudhtrade.entity.Country;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, UUID> {
    List<Country> findAllByOrderByDisplayOrderAscNameAsc();
    Optional<Country> findByNameIgnoreCase(String name);
    Optional<Country> findByCodeIgnoreCase(String code);
}
