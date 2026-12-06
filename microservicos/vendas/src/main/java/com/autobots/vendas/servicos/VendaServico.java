package com.autobots.vendas.servicos;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.autobots.vendas.comunicacao.ConectorAutomanager;
import com.autobots.vendas.modelos.Venda;

@Service
public class VendaServico {

    @Autowired
    private ConectorAutomanager automanager;

    public List<Venda> listarPorEmpresaNoPeriodo(long empresaId, LocalDate inicio, LocalDate fim,
            String autorizacao) {
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data de inicio nao pode ser posterior a data de fim");
        }
        List<Venda> vendas = automanager.obter("/empresa/{empresaId}/vendas",
                new ParameterizedTypeReference<List<Venda>>() {
                }, autorizacao, empresaId);
        return vendas.stream()
                .filter(venda -> noPeriodo(venda.getCadastro(), inicio, fim))
                .collect(Collectors.toList());
    }

    private boolean noPeriodo(Date cadastro, LocalDate inicio, LocalDate fim) {
        if (cadastro == null) {
            return false;
        }
        LocalDate dia = cadastro.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        return !dia.isBefore(inicio) && !dia.isAfter(fim);
    }
}
