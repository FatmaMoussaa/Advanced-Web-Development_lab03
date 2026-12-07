package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsageService {

    private final EngineerRepository engineerRepository;
    private final LlmModelRepository llmModelRepository;
    private final UsageLogRepository usageLogRepository;

    public UsageService(EngineerRepository engineerRepository,
                        LlmModelRepository llmModelRepository,
                        UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.llmModelRepository = llmModelRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional
    public UsageResponse recordUsage(UsageRequest request) {
        if (request.engineerId() == null || request.modelId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "engineerId and modelId are required");
        }
        if (request.inputTokens() == null || request.outputTokens() == null
                || request.inputTokens() < 0 || request.outputTokens() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token quantities must be non-negative");
        }

        Engineer engineer = engineerRepository.findById(request.engineerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Engineer not found"));
        LlmModel model = llmModelRepository.findById(request.modelId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found"));

        if (!engineer.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Engineer is not active");
        }
        if (!model.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model is not active");
        }

        UsageLog log = new UsageLog();
        log.setEngineer(engineer);
        log.setModel(model);
        log.setInputTokens(request.inputTokens());
        log.setOutputTokens(request.outputTokens());
        log.setPurpose(request.purpose());
        log.setUsedAt(LocalDateTime.now());

        return toResponse(usageLogRepository.save(log));
    }

    @Transactional(readOnly = true)
    public List<UsageResponse> getAllUsages() {
        return usageLogRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public QuotaResponse getQuota(Long engineerId) {
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Engineer not found"));

        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        long consumed = usageLogRepository.sumConsumedTokens(engineerId, start, end);
        long limit = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(limit - consumed, 0);
        double percentage = limit > 0
                ? Math.round(consumed * 1000.0 / limit) / 10.0
                : (consumed > 0 ? 100.0 : 0.0);

        String status;
        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new QuotaResponse(engineer.getId(), engineer.getFullName(), consumed, limit, remaining, percentage, status);
    }

    private UsageResponse toResponse(UsageLog u) {
        return new UsageResponse(u.getId(), u.getEngineer().getFullName(), u.getModel().getModelName(),
                u.getInputTokens(), u.getOutputTokens(), u.getPurpose(), u.getUsedAt());
    }
}