package com.autobots.clientes.controles;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.clientes.configuracao.Autorizacoes;
import com.autobots.clientes.modelos.Usuario;
import com.autobots.clientes.servicos.ClienteServico;

@RestController
public class ClienteControle {

    @Autowired
    private ClienteServico servico;

    @PreAuthorize(Autorizacoes.FUNCIONARIOS)
    @GetMapping("/empresa/{empresaId}/clientes")
    public ResponseEntity<List<Usuario>> obterClientes(@PathVariable long empresaId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacao) {
        return ResponseEntity.ok(servico.listarPorEmpresa(empresaId, autorizacao));
    }
}
