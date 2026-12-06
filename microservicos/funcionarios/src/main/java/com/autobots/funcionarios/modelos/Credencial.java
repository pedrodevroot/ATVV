package com.autobots.funcionarios.modelos;

import java.util.Date;

import lombok.Data;

@Data
public class Credencial {
    private Long id;
    private String tipo;
    private Date criacao;
    private Date ultimoAcesso;
    private Boolean inativo;
    private String nomeUsuario;
    private Long codigo;
}
