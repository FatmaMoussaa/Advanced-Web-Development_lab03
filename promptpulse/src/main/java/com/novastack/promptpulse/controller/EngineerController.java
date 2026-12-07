package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.service.EngineerService;
import com.novastack.promptpulse.service.UsageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/engineers")
public class EngineerController {

    private final EngineerService engineerService;
    private final UsageService usageService;

    public EngineerController(EngineerService engineerService, UsageService usageService) {
        this.engineerService = engineerService;
        this.usageService = usageService;
    }

    @GetMapping
    public List<EngineerResponse> getAllEngineers() {
        return engineerService.getAllEngineers();
    }

    @GetMapping("/{id}/quota")
    public QuotaResponse getQuota(@PathVariable Long id) {
        return usageService.getQuota(id);
    }
}