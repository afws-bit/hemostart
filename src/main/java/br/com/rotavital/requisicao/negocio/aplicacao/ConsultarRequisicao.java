package br.com.rotavital.requisicao.negocio.aplicacao;

/**
 * Interface pública do contexto Requisição: é por aqui que outros contextos
 * perguntam sobre requisições, sem tocar na tabela nem no repositório dela.
 * Classe Java pura; a implementação fica em requisicao.dados.
 */
public interface ConsultarRequisicao {

    /** A requisição existe e pode receber a reserva de uma bolsa? */
    boolean existe(String requisicaoId);
}
