package br.com.rotavital.estoque.dados;

import br.com.rotavital.estoque.negocio.aplicacao.ConsultaRequisicoes;
import br.com.rotavital.requisicao.negocio.aplicacao.ConsultarRequisicao;
import org.springframework.stereotype.Component;

/**
 * Camada anticorrupção (ACL) Requisição → Estoque, como no mapa de contextos.
 * Traduz a porta do Estoque (ConsultaRequisicoes) para a interface pública do
 * contexto Requisição (ConsultarRequisicao). O Estoque não acessa a tabela nem
 * o repositório da Requisição.
 */
@Component
public class RequisicaoAcl implements ConsultaRequisicoes {

    private final ConsultarRequisicao requisicao;

    public RequisicaoAcl(ConsultarRequisicao requisicao) {
        this.requisicao = requisicao;
    }

    @Override
    public boolean existe(String requisicaoId) {
        return requisicao.existe(requisicaoId);
    }
}
