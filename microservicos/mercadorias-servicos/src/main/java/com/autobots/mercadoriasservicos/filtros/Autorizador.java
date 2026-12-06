package com.autobots.mercadoriasservicos.filtros;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.autobots.mercadoriasservicos.jwt.ProvedorJwt;

import io.jsonwebtoken.Claims;

public class Autorizador extends OncePerRequestFilter {
    private static final String PREFIXO = "Bearer ";

    private final ProvedorJwt provedorJwt;

    public Autorizador(ProvedorJwt provedorJwt) {
        this.provedorJwt = provedorJwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta,
            FilterChain cadeia) throws ServletException, IOException {
        String cabecalho = requisicao.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
            Claims reivindicacoes = provedorJwt.validarJwt(cabecalho.substring(PREFIXO.length()).trim());
            if (reivindicacoes != null) {
                List<SimpleGrantedAuthority> autoridades = provedorJwt.obterPerfis(reivindicacoes).stream()
                        .map(perfil -> new SimpleGrantedAuthority("ROLE_" + perfil))
                        .collect(Collectors.toList());
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(reivindicacoes.getSubject(), null, autoridades));
            }
        }
        cadeia.doFilter(requisicao, resposta);
    }
}
