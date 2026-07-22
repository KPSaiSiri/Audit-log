package com.audit.auditframework.aspect.com.audit.auditframework.aspect;

import com.audit.auditframework.entity.AuditLog;
import com.audit.auditframework.repository.AuditRepository;
import com.audit.auditframework.util.CorrelationIdUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import com.audit.auditframework.util.TraceIdUtil;
import org.springframework.beans.factory.annotation.Value;

@Aspect
@Component
public class AuditAspect {

    @Autowired
    private AuditRepository auditRepository;

    @Around(
            "execution(* com.audit.auditframework.controller..*(..)) " +
            "&& !execution(* com.audit.auditframework.controller.AuditController.*(..))"
    )
    public Object auditApi(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {

        long startTime = System.currentTimeMillis();

        Object response = null;

        String status = "SUCCESS";
        String exceptionMessage = null;

        try {

            response = joinPoint.proceed();

        } catch (Exception e) {

            status = "FAILED";
            exceptionMessage = e.getMessage();

            throw e;
        }

        long endTime = System.currentTimeMillis();

        AuditLog auditLog = new AuditLog();

        // API Name
        auditLog.setApiName(
                joinPoint.getSignature().getName()
        );

        // Execution Time
        auditLog.setExecutionTime(
                endTime - startTime
        );

        // Timestamp
        auditLog.setTimestamp(
                LocalDateTime.now()
        );

        // Status
        auditLog.setStatus(status);

        // Exception Message
        auditLog.setExceptionMessage(exceptionMessage);

        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder.getRequestAttributes();

        if (attributes != null) {

            HttpServletRequest request =
                    attributes.getRequest();

            HttpServletResponse responseObject =
                    attributes.getResponse();

            // Correlation ID
            auditLog.setCorrelationId(
                    CorrelationIdUtil.getCorrelationId(request)
            );

            auditLog.setTraceId(
            TraceIdUtil.getTraceId(request)
        );

            // HTTP Method
            auditLog.setHttpMethod(
                    request.getMethod()
            );

            // IP Address
            auditLog.setIpAddress(
                    request.getRemoteAddr()
            );

            // User Agent
            auditLog.setUserAgent(
                    request.getHeader("User-Agent")
            );

            // Status Code
            if (responseObject != null) {

                auditLog.setStatusCode(
                        responseObject.getStatus()
                );
            }

            // Request Body
            ContentCachingRequestWrapper requestWrapper =
                    WebUtils.getNativeRequest(
                            request,
                            ContentCachingRequestWrapper.class
                    );

            if (requestWrapper != null) {

                String requestBody =
                        new String(
                                requestWrapper.getContentAsByteArray(),
                                StandardCharsets.UTF_8
                        );

                if (!requestBody.isBlank()) {

                    auditLog.setRequestBody(requestBody);
                }
            }

            // Response Body
            ContentCachingResponseWrapper responseWrapper =
                    WebUtils.getNativeResponse(
                            responseObject,
                            ContentCachingResponseWrapper.class
                    );

            if (responseWrapper != null) {

                String responseBody =
                        new String(
                                responseWrapper.getContentAsByteArray(),
                                StandardCharsets.UTF_8
                        );

                if (!responseBody.isBlank()) {

                    auditLog.setResponseBody(responseBody);
                }
            }
        }

        auditRepository.save(auditLog);

        return response;
    }
}