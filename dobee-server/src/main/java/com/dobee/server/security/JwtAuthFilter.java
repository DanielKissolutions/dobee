package com.dobee.server.security;

import com.dobee.server.config.AppProperties;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final byte[] secret;
    private final String expectedIssuer;
    private final String expectedAudience;

    public JwtAuthFilter(AppProperties properties) {
        this.secret = properties.getSecurity().getJwt().getSecret().getBytes();
        this.expectedIssuer = properties.getSecurity().getJwt().getIssuer();
        this.expectedAudience = properties.getSecurity().getJwt().getAudience();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                SignedJWT jwt = SignedJWT.parse(token);
                if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm())) {
                    throw new SecurityException("Unsupported JWT alg");
                }
                if (!jwt.verify(new MACVerifier(secret))) {
                    throw new SecurityException("Bad signature");
                }
                if (!expectedIssuer.equals(jwt.getJWTClaimsSet().getIssuer())) {
                    throw new SecurityException("Bad issuer");
                }
                if (jwt.getJWTClaimsSet().getAudience() == null || !jwt.getJWTClaimsSet().getAudience().contains(expectedAudience)) {
                    throw new SecurityException("Bad audience");
                }
                Date exp = jwt.getJWTClaimsSet().getExpirationTime();
                if (exp == null || exp.toInstant().isBefore(Instant.now())) {
                    throw new SecurityException("Expired");
                }
                String subject = jwt.getJWTClaimsSet().getSubject();
                List<String> roles = (List<String>) jwt.getJWTClaimsSet().getClaim("roles");
                Collection<? extends GrantedAuthority> authorities = roles == null ? List.of() : roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
                Authentication auth = new UsernamePasswordAuthenticationToken(subject, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (ParseException | SecurityException e) {
                SecurityContextHolder.clearContext();
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}


