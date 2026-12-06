package com.autobots.funcionarios.modelos;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class Usuario {
    private Long id;
    private String nome;
    private String nomeSocial;
    private Date dataNascimento;
    private Date dataCadastro;
    private Long empresaId;
    private List<String> perfis = new ArrayList<>();
    private Endereco endereco;
    private List<Documento> documentos = new ArrayList<>();
    private List<Telefone> telefones = new ArrayList<>();
    private List<Email> emails = new ArrayList<>();
    private List<Credencial> credenciais = new ArrayList<>();
}
