package com.autobots.mercadoriasservicos.excecoes;

import java.time.LocalDateTime;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestControllerAdvice
public class ManipuladorDeExcecoes {

    @Autowired
    private ObjectMapper mapeador;

    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<ErroResposta> repassarErroDoAutomanager(
            HttpStatusCodeException excecao, HttpServletRequest requisicao) {
        HttpStatus status = HttpStatus.resolve(excecao.getRawStatusCode());
        if (status == null) {
            status = HttpStatus.BAD_GATEWAY;
        }
        return montar(status, lerMensagem(excecao.getResponseBodyAsString()), requisicao);
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErroResposta> tratarAutomanagerIndisponivel(
            ResourceAccessException excecao, HttpServletRequest requisicao) {
        return montar(HttpStatus.SERVICE_UNAVAILABLE,
                "O automanager nao respondeu. Verifique se ele esta em execucao.", requisicao);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResposta> tratarParametroAusente(
            MissingServletRequestParameterException excecao, HttpServletRequest requisicao) {
        return montar(HttpStatus.BAD_REQUEST,
                "O parametro " + excecao.getParameterName() + " e obrigatorio", requisicao);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> tratarParametroInvalido(
            MethodArgumentTypeMismatchException excecao, HttpServletRequest requisicao) {
        return montar(HttpStatus.BAD_REQUEST,
                "O valor " + excecao.getValue() + " nao e aceito no parametro " + excecao.getName(), requisicao);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResposta> tratarArgumentoInvalido(
            IllegalArgumentException excecao, HttpServletRequest requisicao) {
        return montar(HttpStatus.BAD_REQUEST, excecao.getMessage(), requisicao);
    }

    private String lerMensagem(String corpo) {
        try {
            JsonNode json = mapeador.readTree(corpo);
            if (json != null && json.hasNonNull("mensagem")) {
                return json.get("mensagem").asText();
            }
        } catch (JsonProcessingException excecao) {
            // corpo que nao e JSON: fica a mensagem padrao abaixo
        }
        return "O automanager recusou a requisicao";
    }

    private ResponseEntity<ErroResposta> montar(HttpStatus status, String mensagem,
            HttpServletRequest requisicao) {
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                requisicao.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
