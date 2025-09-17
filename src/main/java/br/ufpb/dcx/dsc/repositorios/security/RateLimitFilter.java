package br.ufpb.dcx.dsc.repositorios.security;

import br.ufpb.dcx.dsc.repositorios.config.RateLimitService;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    @Autowired
    private RateLimitService rateLimitService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        String clientIp = getClientIP(request);
        Bucket bucket = rateLimitService.resolveBucket(clientIp);
        
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        
        if (probe.isConsumed()) {
            // Adiciona headers informativos sobre rate limit
            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
        } else {
            // Rate limit excedido - retorna HTTP 429
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.addHeader("X-Rate-Limit-Retry-After-Seconds", 
                             String.valueOf(probe.getNanosToWaitForRefill() / 1_000_000_000));
            
            String jsonResponse = "{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Try again later.\"}";
            response.getWriter().write(jsonResponse);
        }
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty() && !"unknown".equalsIgnoreCase(xfHeader)) {
            return xfHeader.split(",")[0].trim();
        }
        
        String xrealIp = request.getHeader("X-Real-IP");
        if (xrealIp != null && !xrealIp.isEmpty() && !"unknown".equalsIgnoreCase(xrealIp)) {
            return xrealIp;
        }
        
        return request.getRemoteAddr();
    }
}
