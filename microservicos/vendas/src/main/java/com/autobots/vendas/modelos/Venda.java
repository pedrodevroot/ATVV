package com.autobots.vendas.modelos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class Venda {
    private Long id;
    private Date cadastro;
    private String identificacao;
    private Long clienteId;
    private Long funcionarioId;
    private Long veiculoId;
    private BigDecimal valorTotal;
    private List<ItemVenda> itens = new ArrayList<>();
    private List<Servico> servicos = new ArrayList<>();
}
