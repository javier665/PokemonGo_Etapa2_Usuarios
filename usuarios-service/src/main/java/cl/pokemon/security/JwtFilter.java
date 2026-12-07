package cl.pokemon.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService j;

    public JwtFilter(JwtService j) {
        this.j = j;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest q,
            HttpServletResponse s,
            FilterChain c
    ) throws ServletException, IOException {

        String h = q.getHeader("Authorization");

        if (h != null && h.startsWith("Bearer ")) {
            try {
                var claims = j.parse(h.substring(7));
                String role = claims.get("role", String.class);

                if (!"ADMIN".equals(role)
                        && !"ENTRENADOR".equals(role)) {
                    throw new IllegalArgumentException();
                }

                var auth = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(auth);

            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }

        c.doFilter(q, s);
    }
}
