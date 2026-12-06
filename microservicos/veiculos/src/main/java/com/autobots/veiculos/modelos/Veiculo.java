package com.autobots.veiculos.modelos;

import lombok.Data;

@Data
public class Veiculo {
    private Long id;
    private String tipo;
    private String modelo;
    private String placa;
    private Long proprietarioId;
}
