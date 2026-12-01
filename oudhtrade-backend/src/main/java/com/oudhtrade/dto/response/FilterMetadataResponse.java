package com.oudhtrade.dto.response;

import java.util.List;
import java.util.UUID;

public record FilterMetadataResponse(
        List<CountryItem> countries,
        List<RegionItem> regions,
        List<RoleItem> roles,
        List<ConditionItem> conditions
) {
    public record CountryItem(UUID id, String code, String name, boolean fallback, int displayOrder) {}
    public record RegionItem(UUID id, UUID countryId, String countryName, String code, String name) {}
    public record RoleItem(UUID id, String code, String name, String category, int displayOrder) {}
    public record ConditionItem(UUID id, String code, String name, String description, int displayOrder) {}
}
