package com.example.parking_management.limite;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Guarda la IP del cliente para el límite de intentos (RNF-13). Corre antes que ForwardedHeaderFilter, que esconde
// X-Forwarded-For y deja en getRemoteAddr() la primera entrada, la que el cliente puede inventar (R16, CS-02).
public class IpDelClienteFilter extends OncePerRequestFilter {

    public static final String ATRIBUTO = IpDelClienteFilter.class.getName() + ".ip";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        request.setAttribute(ATRIBUTO, ipDe(request));
        filterChain.doFilter(request, response);
    }

    // La última entrada de X-Forwarded-For es la que agrega el router de Heroku; las anteriores las manda el cliente.
    static String ipDe(HttpServletRequest request) {
        String reenviadoPor = request.getHeader("X-Forwarded-For");
        if (reenviadoPor != null) {
            String ultima = reenviadoPor.substring(reenviadoPor.lastIndexOf(',') + 1).strip();
            if (!ultima.isEmpty()) {
                return ultima;
            }
        }
        return request.getRemoteAddr();
    }
}
