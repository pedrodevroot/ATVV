package com.autobots.automanager.jwt;

import java.util.Collection;
import java.util.Date;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

class GeradorJwt {
    static final String PERFIS = "perfis";

    private final SecretKey chave;
    private final long duracao;

    GeradorJwt(SecretKey chave, long duracao) {
        this.chave = chave;
        this.duracao = duracao;
    }

    String gerarJwt(String nomeUsuario, Collection<String> perfis) {
        Date agora = new Date();
        return Jwts.builder()
                .setSubject(nomeUsuario)
                .claim(PERFIS, perfis)
                .setIssuedAt(agora)
                .setExpiration(new Date(agora.getTime() + duracao))
                .signWith(chave, SignatureAlgorithm.HS512)
                .compact();
    }
}
