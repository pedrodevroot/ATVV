package com.autobots.mercadoriasservicos.configuracao;

public final class Autorizacoes {
    public static final String FUNCIONARIOS = "hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')";
    public static final String ADMINISTRADOR_E_GERENTE = "hasAnyRole('ADMINISTRADOR','GERENTE')";
    public static final String ADMINISTRADOR = "hasRole('ADMINISTRADOR')";

    private Autorizacoes() {
    }
}
