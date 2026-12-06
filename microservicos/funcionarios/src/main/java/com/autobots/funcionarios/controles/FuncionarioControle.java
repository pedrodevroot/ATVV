package com.autobots.funcionarios.controles;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.funcionarios.configuracao.Autorizacoes;
import com.autobots.funcionarios.modelos.Usuario;
import com.autobots.funcionarios.servicos.FuncionarioServico;

@RestController
public class FuncionarioControle {

    @Autowired
    private FuncionarioServico servico;

    @PreAuthorize(Autorizacoes.ADMINISTRADOR)
    @GetMapping("/empresa/{empresaId}/funcionarios")
    public ResponseEntity<List<Usuario>> obterFuncionarios(@PathVariable long empresaId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacao) {
        return ResponseEntity.ok(servico.listarPorEmpresa(empresaId, autorizacao));
    }
}
