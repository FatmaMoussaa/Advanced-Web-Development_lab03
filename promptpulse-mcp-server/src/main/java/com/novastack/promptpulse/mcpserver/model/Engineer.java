package com.novastack.promptpulse.mcpserver.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "engineers")
public class Engineer {

    @Id
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "monthly_token_limit")
    private long monthlyTokenLimit;

    public Engineer() {}

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public long getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }
}