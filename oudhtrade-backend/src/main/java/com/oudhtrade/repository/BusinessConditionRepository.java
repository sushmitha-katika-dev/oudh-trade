package com.oudhtrade.repository;

import com.oudhtrade.entity.BusinessConditionEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessConditionRepository extends JpaRepository<BusinessConditionEntity, UUID> {
    List<BusinessConditionEntity> findAllByOrderByDisplayOrderAscNameAsc();
}
