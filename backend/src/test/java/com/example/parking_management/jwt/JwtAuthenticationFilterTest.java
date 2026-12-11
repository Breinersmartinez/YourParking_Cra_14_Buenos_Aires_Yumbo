package com.example.parking_management.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// RF-32: un token que no sirve deja la petición sin sesión y sin cortarla; la regla de la ruta decide si da 401.
class JwtAuthenticationFilterTest {

    private final JwtService jwtService = mock(JwtService.class);
    private final UserDetailsService userDetailsService = mock(UserDetailsService.class);
    private final JwtAuthenticationFilter filtro = new JwtAuthenticationFilter(jwtService, userDetailsService);

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private MockFilterChain pasar(String authorization) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (authorization != null) {
            request.addHeader("Authorization", authorization);
        }
        MockFilterChain chain = new MockFilterChain();
        filtro.doFilter(request, new MockHttpServletResponse(), chain);
        return chain;
    }

    private UserDetails usuario(boolean activo) {
        return User.withUsername("ana@ejemplo.test").password("x").disabled(!activo).authorities("ROLE_ADMIN").build();
    }

    @Test
    void sinCabeceraSigueSinSesion() throws Exception {
        assertThat(pasar(null).getRequest()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void tokenVencidoSigueSinSesion() throws Exception {
        when(jwtService.extractUsername("vencido")).thenThrow(new ExpiredJwtException(null, null, "vencido"));
        assertThat(pasar("Bearer vencido").getRequest()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void usuarioQueYaNoExisteSigueSinSesion() throws Exception {
        when(jwtService.extractUsername("t")).thenReturn("ana@ejemplo.test");
        when(userDetailsService.loadUserByUsername(anyString())).thenThrow(new UsernameNotFoundException("no"));
        assertThat(pasar("Bearer t").getRequest()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void usuarioDesactivadoSigueSinSesion() throws Exception {
        UserDetails desactivado = usuario(false);
        when(jwtService.extractUsername("t")).thenReturn("ana@ejemplo.test");
        when(userDetailsService.loadUserByUsername("ana@ejemplo.test")).thenReturn(desactivado);
        when(jwtService.isTokenValid(any(), any())).thenCallRealMethod();
        pasar("Bearer t");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void tokenValidoAbreSesion() throws Exception {
        UserDetails activo = usuario(true);
        when(jwtService.extractUsername("t")).thenReturn("ana@ejemplo.test");
        when(userDetailsService.loadUserByUsername("ana@ejemplo.test")).thenReturn(activo);
        when(jwtService.isTokenValid(any(), any())).thenCallRealMethod();
        pasar("Bearer t");
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("ana@ejemplo.test");
    }
}
