package com.autobots.clientes.servicos;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.autobots.clientes.comunicacao.ConectorAutomanager;
import com.autobots.clientes.modelos.Usuario;

@Service
public class ClienteServico {
    private static final String PERFIL_CLIENTE = "CLIENTE";

    @Autowired
    private ConectorAutomanager automanager;

    public List<Usuario> listarPorEmpresa(long empresaId, String autorizacao) {
        List<Usuario> usuarios = automanager.obter("/empresa/{empresaId}/usuarios",
                new ParameterizedTypeReference<List<Usuario>>() {
                }, autorizacao, empresaId);
        return usuarios.stream()
                .filter(usuario -> usuario.getPerfis().contains(PERFIL_CLIENTE))
                .collect(Collectors.toList());
    }
}
