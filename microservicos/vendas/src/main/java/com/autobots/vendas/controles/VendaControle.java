package com.autobots.vendas.controles;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.vendas.configuracao.Autorizacoes;
import com.autobots.vendas.modelos.Venda;
import com.autobots.vendas.servicos.VendaServico;

@RestController
public class VendaControle {

    @Autowired
    private VendaServico servico;

    @PreAuthorize(Autorizacoes.ADMINISTRADOR_E_GERENTE)
    @GetMapping("/empresa/{empresaId}/vendas")
    public ResponseEntity<List<Venda>> obterVendas(@PathVariable long empresaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacao) {
        return ResponseEntity.ok(servico.listarPorEmpresaNoPeriodo(empresaId, inicio, fim, autorizacao));
    }
}
