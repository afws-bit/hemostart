package br.com.rotavital.estoque.negocio.aplicacao;

import br.com.rotavital.estoque.negocio.dominio.CodigoBolsa;

public class BolsaNaoEncontradaException extends RuntimeException {

    public BolsaNaoEncontradaException(CodigoBolsa codigo) {
        super("Bolsa " + codigo + " não encontrada");
    }
}
