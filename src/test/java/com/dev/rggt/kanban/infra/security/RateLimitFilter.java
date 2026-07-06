package com.dev.rggt.kanban.infra.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void setUp() {
        rateLimitFilter = new RateLimitFilter();
    }

    @Test
    void rutaNoLimitada_deberiaPasarSinRestricciones() throws Exception {
        when(request.getServletPath()).thenReturn("/usuario/rafael");

        rateLimitFilter.doFilterInternal(request, response, filterChain);

        // No es /login ni /registro, debería pasar directo sin tocar el rate limit
        verify(filterChain, times(1)).doFilter(request, response);
        verify(response, never()).setStatus(anyInt());
    }

    @Test
    void primerasCincoPeticiones_deberianPasar() throws Exception {
        when(request.getServletPath()).thenReturn("/login");
        when(request.getRemoteAddr()).thenReturn("192.168.1.1");
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);

        for (int i = 0; i < 5; i++) {
            rateLimitFilter.doFilterInternal(request, response, filterChain);
        }

        // Las 5 peticiones permitidas deberían pasar al filterChain
        verify(filterChain, times(5)).doFilter(request, response);
    }

    @Test
    void sextaPeticion_deberiaSerBloqueada() throws Exception {
        when(request.getServletPath()).thenReturn("/login");
        when(request.getRemoteAddr()).thenReturn("192.168.1.2");
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);

        StringWriter stringWriter = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(stringWriter));

        // Consumimos los 5 tokens disponibles
        for (int i = 0; i < 5; i++) {
            rateLimitFilter.doFilterInternal(request, response, filterChain);
        }

        // La sexta debería ser bloqueada
        rateLimitFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(5)).doFilter(request, response); // solo 5 pasaron
        verify(response, times(1)).setStatus(429); // TOO_MANY_REQUESTS
    }

    @Test
    void diferentesIps_deberianTenerLimitesIndependientes() throws Exception {
        when(request.getServletPath()).thenReturn("/registro");
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);

        // IP A consume sus 5 tokens
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        for (int i = 0; i < 5; i++) {
            rateLimitFilter.doFilterInternal(request, response, filterChain);
        }

        // IP B debería tener sus propios 5 tokens disponibles
        when(request.getRemoteAddr()).thenReturn("10.0.0.2");
        rateLimitFilter.doFilterInternal(request, response, filterChain);

        // IP A: 5 pasaron, IP B: 1 pasó = 6 en total
        verify(filterChain, times(6)).doFilter(request, response);
    }

    @Test
    void usaXForwardedFor_siEstaPresente() throws Exception {
        when(request.getServletPath()).thenReturn("/login");
        when(request.getHeader("X-Forwarded-For")).thenReturn("203.0.113.5");

        rateLimitFilter.doFilterInternal(request, response, filterChain);

        // No debería llamar a getRemoteAddr porque X-Forwarded-For ya tiene valor
        verify(request, never()).getRemoteAddr();
        verify(filterChain, times(1)).doFilter(request, response);
    }
}