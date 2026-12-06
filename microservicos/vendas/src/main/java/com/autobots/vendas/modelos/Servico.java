package com.autobots.vendas.modelos;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class Servico {
    private Long id;
    private String nome;
    private String descricao;
    private BigDecimal valor;
}
