package com.novastack.promptpulse.mcpserver.tools;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class MonthlyUsageTools {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository, UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(name = "getMonthlyUsage",
            description = "Returns the AI token usage of an engineer for the current calendar month: consumed tokens, monthly quota, remaining tokens and status")
    public MonthlyUsageResult getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, for example Nour Ben Salem", required = true) String fullName) {

        Engineer engineer = engineerRepository.findByFullNameIgnoreCase(fullName.trim()).orElse(null);
        if (engineer == null) {
            return new MonthlyUsageResult(fullName, 0, 0, 0, 0.0, "Engineer not found");
        }

        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        long consumed = usageLogRepository.sumConsumedTokens(engineer.getId(), start, end);
        long quota = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(quota - consumed, 0);
        double percentage = quota > 0
                ? Math.round(consumed * 1000.0 / quota) / 10.0
                : (consumed > 0 ? 100.0 : 0.0);

        String status;
        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new MonthlyUsageResult(engineer.getFullName(), consumed, quota, remaining, percentage, status);
    }

    public record MonthlyUsageResult(String engineerName, long consumedTokens, long monthlyQuota,
                                     long remainingTokens, double usagePercentage, String status) {
    }
}