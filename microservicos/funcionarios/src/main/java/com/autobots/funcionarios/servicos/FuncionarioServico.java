package com.autobots.funcionarios.servicos;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.autobots.funcionarios.comunicacao.ConectorAutomanager;
import com.autobots.funcionarios.modelos.Usuario;

@Service
public class FuncionarioServico {
    private static final Set<String> PERFIS_DE_FUNCIONARIO = Set.of("ADMINISTRADOR", "GERENTE", "VENDEDOR");

    @Autowired
    private ConectorAutomanager automanager;

    public List<Usuario> listarPorEmpresa(long empresaId, String autorizacao) {
        List<Usuario> usuarios = automanager.obter("/empresa/{empresaId}/usuarios",
                new ParameterizedTypeReference<List<Usuario>>() {
                }, autorizacao, empresaId);
        return usuarios.stream()
                .filter(usuario -> usuario.getPerfis().stream().anyMatch(PERFIS_DE_FUNCIONARIO::contains))
                .collect(Collectors.toList());
    }
}
