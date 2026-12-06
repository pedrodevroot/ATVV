package com.autobots.mercadoriasservicos.comunicacao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ConectorAutomanager {
    private final RestTemplate restTemplate;
    private final String url;

    public ConectorAutomanager(RestTemplateBuilder construtor, @Value("${automanager.url}") String url) {
        this.restTemplate = construtor.build();
        this.url = url;
    }

    public <T> T obter(String caminho, ParameterizedTypeReference<T> tipo, String autorizacao,
            Object... variaveis) {
        HttpHeaders cabecalhos = new HttpHeaders();
        cabecalhos.set(HttpHeaders.AUTHORIZATION, autorizacao);
        return restTemplate.exchange(url + caminho, HttpMethod.GET, new HttpEntity<>(cabecalhos), tipo, variaveis)
                .getBody();
    }
}
