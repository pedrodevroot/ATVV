package com.autobots.mercadoriasservicos.jwt;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class ProvedorJwt {
    public static final String PERFIS = "perfis";

    private final SecretKey chave;

    public ProvedorJwt(@Value("${jwt.secret}") String segredo) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 64) {
            throw new IllegalArgumentException("A propriedade jwt.secret deve ter ao menos 64 bytes");
        }
        this.chave = Keys.hmacShaKeyFor(bytes);
    }

    public Claims validarJwt(String jwt) {
        if (jwt == null || jwt.isBlank()) {
            return null;
        }
        Claims reivindicacoes;
        try {
            reivindicacoes = Jwts.parserBuilder().setSigningKey(chave).build().parseClaimsJws(jwt).getBody();
        } catch (JwtException | IllegalArgumentException excecao) {
            return null;
        }
        String nomeUsuario = reivindicacoes.getSubject();
        Date expiracao = reivindicacoes.getExpiration();
        if (nomeUsuario == null || nomeUsuario.isBlank() || expiracao == null || !expiracao.after(new Date())) {
            return null;
        }
        return reivindicacoes;
    }

    public List<String> obterPerfis(Claims reivindicacoes) {
        Object perfis = reivindicacoes.get(PERFIS);
        if (!(perfis instanceof List)) {
            return List.of();
        }
        return ((List<?>) perfis).stream().map(String::valueOf).collect(Collectors.toList());
    }
}
