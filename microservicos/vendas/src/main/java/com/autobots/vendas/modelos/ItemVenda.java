package com.autobots.vendas.modelos;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ItemVenda {
    private Long id;
    private Long mercadoriaId;
    private String nome;
    private Long quantidade;
    private BigDecimal valorUnitario;
}
