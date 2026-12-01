package com.oudhtrade.service.impl;

import com.oudhtrade.dto.response.FilterMetadataResponse;
import com.oudhtrade.repository.BusinessConditionRepository;
import com.oudhtrade.repository.CountryRepository;
import com.oudhtrade.repository.RegionRepository;
import com.oudhtrade.repository.RoleRepository;
import com.oudhtrade.service.MetadataService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MetadataServiceImpl implements MetadataService {

    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final RoleRepository roleRepository;
    private final BusinessConditionRepository conditionRepository;

    public MetadataServiceImpl(
            CountryRepository countryRepository,
            RegionRepository regionRepository,
            RoleRepository roleRepository,
            BusinessConditionRepository conditionRepository) {
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.roleRepository = roleRepository;
        this.conditionRepository = conditionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public FilterMetadataResponse getFilterMetadata() {
        List<FilterMetadataResponse.CountryItem> countries = countryRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(c -> new FilterMetadataResponse.CountryItem(c.getId(), c.getCode(), c.getName(), c.isFallback(), c.getDisplayOrder()))
                .toList();

        List<FilterMetadataResponse.RegionItem> regions = regionRepository.findAllByOrderByNameAsc()
                .stream()
                .map(r -> new FilterMetadataResponse.RegionItem(r.getId(), r.getCountry().getId(), r.getCountry().getName(), r.getCode(), r.getName()))
                .toList();

        List<FilterMetadataResponse.RoleItem> roles = roleRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(r -> new FilterMetadataResponse.RoleItem(r.getId(), r.getCode(), r.getName(), r.getCategory(), r.getDisplayOrder()))
                .toList();

        List<FilterMetadataResponse.ConditionItem> conditions = conditionRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(c -> new FilterMetadataResponse.ConditionItem(c.getId(), c.getCode(), c.getName(), c.getDescription(), c.getDisplayOrder()))
                .toList();

        return new FilterMetadataResponse(countries, regions, roles, conditions);
    }
}
