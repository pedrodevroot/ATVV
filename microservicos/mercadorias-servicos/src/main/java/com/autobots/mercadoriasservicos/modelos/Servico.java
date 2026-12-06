package com.autobots.mercadoriasservicos.modelos;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class Servico {
    private Long id;
    private String nome;
    private String descricao;
    private Date cadastro;
    private BigDecimal valor;
}
