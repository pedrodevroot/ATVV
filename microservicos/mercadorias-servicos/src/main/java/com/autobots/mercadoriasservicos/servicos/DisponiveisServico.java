package com.autobots.mercadoriasservicos.servicos;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.autobots.mercadoriasservicos.comunicacao.ConectorAutomanager;
import com.autobots.mercadoriasservicos.modelos.Disponiveis;
import com.autobots.mercadoriasservicos.modelos.Mercadoria;
import com.autobots.mercadoriasservicos.modelos.Servico;

@Service
public class DisponiveisServico {

    @Autowired
    private ConectorAutomanager automanager;

    public Disponiveis listarPorEmpresa(long empresaId, String autorizacao) {
        List<Mercadoria> mercadorias = automanager.obter("/empresa/{empresaId}/mercadorias",
                new ParameterizedTypeReference<List<Mercadoria>>() {
                }, autorizacao, empresaId);
        List<Servico> servicos = automanager.obter("/empresa/{empresaId}/servicos",
                new ParameterizedTypeReference<List<Servico>>() {
                }, autorizacao, empresaId);
        Disponiveis disponiveis = new Disponiveis();
        disponiveis.setMercadorias(mercadorias.stream()
                .filter(mercadoria -> mercadoria.getQuantidade() != null && mercadoria.getQuantidade() > 0)
                .collect(Collectors.toList()));
        disponiveis.setServicos(servicos);
        return disponiveis;
    }
}
