package com.eva.akademikev.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.eva.akademikev.config.RestApis.END_MEETING;
import static com.eva.akademikev.config.RestApis.MEETING;

@Slf4j
@Component
@RequiredArgsConstructor
public class CallbackAuthenticationFilter extends OncePerRequestFilter {
    @Value("${bbb.callback.secret}")
    private String callbackSecret;
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Sadece callback endpoint'leri için kontrol yap
        if (request.getRequestURI().startsWith(MEETING+END_MEETING)) {
            String providedChecksum = request.getHeader("X-BBB-CHECKSUM");
            if (providedChecksum == null) {
                providedChecksum = request.getParameter("checksum");
            }

            String calculatedChecksum = calculateChecksum(request);
            log.debug("Provided checksum: {}", providedChecksum);
            log.debug("Calculated checksum: {}", calculatedChecksum);

            if (providedChecksum != null && providedChecksum.equalsIgnoreCase(calculatedChecksum)) {
                filterChain.doFilter(request, response);
            } else {
                log.warn("Invalid callback checksum");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }
        } else {
            // Callback endpoint'i değilse direkt geçir
            filterChain.doFilter(request, response);
        }
    }

    private String calculateChecksum(HttpServletRequest request) {
        StringBuilder data = new StringBuilder(request.getRequestURI());

        // Query parametrelerini ekle
        String queryString = request.getQueryString();
        if (queryString != null) {
            data.append("?").append(queryString);
        }

        // Secret key'i ekle
        data.append(callbackSecret);

        String rawData = data.toString();
        log.debug("Raw data for checksum: {}", rawData);

        return DigestUtils.sha1Hex(rawData);
    }
}
