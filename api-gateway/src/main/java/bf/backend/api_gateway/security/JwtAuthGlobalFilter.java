package bf.backend.api_gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    @Value("${security.jwt.token.key}")
    private String secret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (path.startsWith("/auth/")) {
            return chain.filter(exchange);
        }

        if (request.getMethod() != null
                && "OPTIONS".equalsIgnoreCase(request.getMethod().name())) {
            return chain.filter(exchange);
        }

        String header = request.getHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        String token = header.substring(7);
        Claims claims;
        try {
            claims = Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return unauthorized(exchange);
        }

        String userId = String.valueOf(claims.get("userId"));
        String role = extractRole(claims);
        Object emailClaim = claims.get("email");
        String email = emailClaim == null ? null : emailClaim.toString();

        if (userId == null || "null".equals(userId) || role == null) {
            return unauthorized(exchange);
        }

        ServerHttpRequest.Builder builder = request.mutate()
                .header("X-User-Id", userId)
                .header("X-User-Role", role);
        if (email != null) {
            builder.header("X-User-Email", email);
        }
        ServerHttpRequest mutated = builder.build();

        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private String extractRole(Claims claims) {
        Object raw = claims.get("roles");
        if (!(raw instanceof List<?> roles) || roles.isEmpty()) {
            return null;
        }
        Object first = roles.get(0);
        String authority;
        if (first instanceof Map<?, ?> map) {
            Object a = map.get("authority");
            authority = a == null ? null : a.toString();
        } else {
            authority = first.toString();
        }
        if (authority == null) {
            return null;
        }
        return authority.startsWith("ROLE_") ? authority.substring(5) : authority;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
