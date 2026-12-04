package pl.psk.czaspracy.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/** Sprawdza naglowek Authorization: Bearer <token> i zapisuje uzytkownika w SecurityContext. */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final String PREFIKS = "Bearer ";

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String naglowek = request.getHeader("Authorization");
        if (naglowek != null && naglowek.startsWith(PREFIKS)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = naglowek.substring(PREFIKS.length()).trim();
            jwtService.odczytajToken(token).ifPresent(dane -> {
                var uprawnienia = List.of(new SimpleGrantedAuthority("ROLE_" + dane.rola().name()));
                var auth = new UsernamePasswordAuthenticationToken(dane.uzytkownikId(), null, uprawnienia);
                SecurityContextHolder.getContext().setAuthentication(auth);
            });
        }
        filterChain.doFilter(request, response);
    }
}