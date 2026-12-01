package com.oudhtrade.repository;

import com.oudhtrade.entity.Region;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegionRepository extends JpaRepository<Region, UUID> {
    List<Region> findByCountryIdOrderByNameAsc(UUID countryId);
    List<Region> findAllByOrderByNameAsc();
}
