package com.audit.auditframework.service;

import com.audit.auditframework.entity.AuditLog;
import com.audit.auditframework.repository.AuditRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditRepository auditRepository;

    public List<AuditLog> getAllAudits() {

        return auditRepository.findAll();

    }

    public List<AuditLog> getAuditByCorrelationId(String correlationId) {

        return auditRepository.findByCorrelationId(correlationId);

    }

    public List<AuditLog> getAuditByUsername(String username) {

        return auditRepository.findByUsername(username);

    }

    public List<AuditLog> getFailedTransactions() {

        return auditRepository.findByStatus("FAILED");

    }

}