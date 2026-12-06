package com.autobots.clientes.modelos;

import java.util.Date;

import lombok.Data;

@Data
public class Documento {
    private Long id;
    private String tipo;
    private Date dataEmissao;
    private String numero;
}
