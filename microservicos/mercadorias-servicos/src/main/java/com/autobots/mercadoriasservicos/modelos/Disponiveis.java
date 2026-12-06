package com.autobots.mercadoriasservicos.modelos;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class Disponiveis {
    private List<Mercadoria> mercadorias = new ArrayList<>();
    private List<Servico> servicos = new ArrayList<>();
}
