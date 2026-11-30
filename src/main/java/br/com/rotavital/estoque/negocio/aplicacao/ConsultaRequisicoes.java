package br.com.rotavital.estoque.negocio.aplicacao;

/**
 * Porta da camada anticorrupção (ACL) entre Requisição e Estoque.
 * O Estoque só precisa saber se a requisição existe; ele não importa o
 * modelo do contexto Requisição. A implementação fica em estoque.dados.
 */
public interface ConsultaRequisicoes {

    boolean existe(String requisicaoId);
}
