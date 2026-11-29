package br.com.rotavital.estoque.negocio.aplicacao;

public class RequisicaoNaoEncontradaException extends RuntimeException {

    public RequisicaoNaoEncontradaException(String requisicaoId) {
        super("Requisição " + requisicaoId + " não encontrada");
    }
}
