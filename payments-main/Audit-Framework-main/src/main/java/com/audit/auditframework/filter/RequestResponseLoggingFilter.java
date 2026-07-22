package com.audit.auditframework.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class RequestResponseLoggingFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        ContentCachingRequestWrapper requestWrapper =
                new ContentCachingRequestWrapper(
                        (HttpServletRequest) request,
                        1024 * 1024
                );

        ContentCachingResponseWrapper responseWrapper =
                new ContentCachingResponseWrapper(
                        (HttpServletResponse) response
                );

        chain.doFilter(
                requestWrapper,
                responseWrapper
        );

        responseWrapper.copyBodyToResponse();
    }
}