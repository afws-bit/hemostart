package br.com.rotavital.estoque.dados;

import br.com.rotavital.estoque.negocio.aplicacao.ConsultaRequisicoes;
import br.com.rotavital.repository.RequisicaoRepository;
import org.springframework.stereotype.Component;

/** Implementação da ACL: consulta o contexto Requisição sem expor o modelo dele ao Estoque. */
@Component
public class ConsultaRequisicoesJpa implements ConsultaRequisicoes {

    private final RequisicaoRepository requisicoes;

    public ConsultaRequisicoesJpa(RequisicaoRepository requisicoes) {
        this.requisicoes = requisicoes;
    }

    @Override
    public boolean existe(String requisicaoId) {
        return requisicaoId != null && requisicoes.existsById(requisicaoId);
    }
}
