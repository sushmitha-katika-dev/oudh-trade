package com.oudhtrade.admin.dto.response;

import java.util.List;

public record FilterOptionsResponse(
        List<String> countries,
        List<String> roleCategories,
        List<String> conditions,
        List<String> regions) {
}
