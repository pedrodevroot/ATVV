package com.autobots.veiculos.servicos;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.autobots.veiculos.comunicacao.ConectorAutomanager;
import com.autobots.veiculos.modelos.Veiculo;
import com.autobots.veiculos.modelos.Venda;

@Service
public class VeiculoServico {

    @Autowired
    private ConectorAutomanager automanager;

    public List<Veiculo> listarAtendidosPorEmpresa(long empresaId, String autorizacao) {
        List<Venda> vendas = automanager.obter("/empresa/{empresaId}/vendas",
                new ParameterizedTypeReference<List<Venda>>() {
                }, autorizacao, empresaId);
        Set<Long> veiculoIds = vendas.stream()
                .map(Venda::getVeiculoId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(TreeSet::new));
        List<Veiculo> veiculos = new ArrayList<>();
        for (Long veiculoId : veiculoIds) {
            veiculos.add(automanager.obter("/veiculo/{veiculoId}",
                    new ParameterizedTypeReference<Veiculo>() {
                    }, autorizacao, veiculoId));
        }
        return veiculos;
    }
}
