package com.dobee.server.security.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class SensitiveHeadersRedactionFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SensitiveHeadersRedactionFilter.class);
    private static final Set<String> SENSITIVE = Set.of("authorization", "cookie", "set-cookie");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        // Minimal example: log headers with masking; avoid logging secrets anywhere else
        for (String name : request.getHeaderNames() == null ? java.util.Collections.<String>emptyList() : java.util.Collections.list(request.getHeaderNames())) {
            String value = request.getHeader(name);
            if (value == null) continue;
            if (SENSITIVE.contains(name.toLowerCase())) {
                log.debug("hdr {}=***masked***", name);
            } else {
                log.debug("hdr {}={}", name, value);
            }
        }
        filterChain.doFilter(request, response);
    }
}


