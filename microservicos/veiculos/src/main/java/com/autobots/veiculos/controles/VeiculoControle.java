package com.autobots.veiculos.controles;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.veiculos.configuracao.Autorizacoes;
import com.autobots.veiculos.modelos.Veiculo;
import com.autobots.veiculos.servicos.VeiculoServico;

@RestController
public class VeiculoControle {

    @Autowired
    private VeiculoServico servico;

    @PreAuthorize(Autorizacoes.ADMINISTRADOR_E_GERENTE)
    @GetMapping("/empresa/{empresaId}/veiculos")
    public ResponseEntity<List<Veiculo>> obterVeiculosAtendidos(@PathVariable long empresaId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacao) {
        return ResponseEntity.ok(servico.listarAtendidosPorEmpresa(empresaId, autorizacao));
    }
}
