package com.autobots.mercadoriasservicos.controles;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.mercadoriasservicos.configuracao.Autorizacoes;
import com.autobots.mercadoriasservicos.modelos.Disponiveis;
import com.autobots.mercadoriasservicos.servicos.DisponiveisServico;

@RestController
public class DisponiveisControle {

    @Autowired
    private DisponiveisServico servico;

    @PreAuthorize(Autorizacoes.FUNCIONARIOS)
    @GetMapping("/empresa/{empresaId}/mercadorias-servicos")
    public ResponseEntity<Disponiveis> obterDisponiveis(@PathVariable long empresaId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacao) {
        return ResponseEntity.ok(servico.listarPorEmpresa(empresaId, autorizacao));
    }
}
