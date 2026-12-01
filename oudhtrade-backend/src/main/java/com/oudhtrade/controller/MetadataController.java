package com.oudhtrade.controller;

import com.oudhtrade.dto.response.FilterMetadataResponse;
import com.oudhtrade.service.MetadataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metadata")
public class MetadataController {

    private final MetadataService metadataService;

    public MetadataController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @GetMapping
    public ResponseEntity<FilterMetadataResponse> getMetadata() {
        return ResponseEntity.ok(metadataService.getFilterMetadata());
    }
}
