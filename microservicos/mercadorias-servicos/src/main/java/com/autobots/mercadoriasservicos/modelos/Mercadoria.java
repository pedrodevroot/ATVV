package com.autobots.mercadoriasservicos.modelos;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class Mercadoria {
    private Long id;
    private String nome;
    private String descricao;
    private Date fabricacao;
    private Date validade;
    private Date cadastro;
    private Long quantidade;
    private BigDecimal valor;
}
