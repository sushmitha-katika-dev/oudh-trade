package com.oudhtrade.admin.controller;

import com.oudhtrade.admin.dto.response.ImpactResponse;
import com.oudhtrade.admin.dto.response.SendResponse;
import com.oudhtrade.admin.service.ChangeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/changes")
public class ChangeController {
    private final ChangeService changeService;

    public ChangeController(ChangeService changeService) {
        this.changeService = changeService;
    }

    @GetMapping
    public ImpactResponse getChanges() {
        return changeService.preview();
    }

    @PostMapping("/preview")
    public ImpactResponse preview() {
        return changeService.preview();
    }

    @PostMapping("/send")
    public SendResponse send() {
        return changeService.send();
    }
}
