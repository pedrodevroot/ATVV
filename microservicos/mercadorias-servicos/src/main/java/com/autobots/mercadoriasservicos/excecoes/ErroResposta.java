package com.autobots.mercadoriasservicos.excecoes;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErroResposta {
    private LocalDateTime momento;
    private int status;
    private String erro;
    private String mensagem;
    private String caminho;
}
