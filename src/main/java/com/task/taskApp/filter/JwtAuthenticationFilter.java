package com.task.taskApp.filter;

import com.task.taskApp.service.CustomUserDetailsService;
import com.task.taskApp.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Obtenemos el header Authorization de la petición HTTP.
        String authHeader = request.getHeader("Authorization");

        // Si no existe el header o no contiene el prefijo Bearer,
        // nuestro filtro no procesa el token y deja continuar la petición.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Eliminamos "Bearer " (7 caracteres) para obtener solamente el JWT.
        String token = authHeader.substring(7);

        try {
            String type = jwtService.extractType(token);

            if (!"access".equals(type)) {
                throw new IllegalArgumentException("Token no válido para acceder a la API");
            }

            // Validamos el token y extraemos el username de su contenido.
            String username = jwtService.extractUsername(token);

            // Comprobamos que no exista ya una autenticación en el contexto.
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // Buscamos al usuario en la BD y obtenemos su UserDetails.
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(username);

//                System.out.println("AUTHORITIES: " + userDetails.getAuthorities());

                // Creamos un objeto Authentication con el usuario y sus roles.
                // null indica que no necesitamos almacenar la contraseña aquí.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                // Agregamos información adicional de la petición HTTP
                // al objeto de autenticación.
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Guardamos la autenticación en el contexto de Spring Security
                // para que reconozca al usuario como autenticado.
                SecurityContextHolder.getContext().setAuthentication(authentication);

//                System.out.println("AUTHENTICATED: " +
//                        SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
//
//                System.out.println("AUTHORITIES: " +
//                        SecurityContextHolder.getContext().getAuthentication().getAuthorities());
            }

            // Si el token es inválido o hay un error de autenticación,
            // limpiamos el contexto para evitar mantener una autenticación.
        } catch (JwtException | IllegalArgumentException | AuthenticationException ex) {
            SecurityContextHolder.clearContext();

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Continuamos con los siguientes filtros de Spring Security.
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().equals("/api/auth/refresh")
                || request.getServletPath().equals("/api/auth/logout");
    }
}
