package br.com.rotavital.requisicao.dados;

import br.com.rotavital.repository.RequisicaoRepository;
import br.com.rotavital.requisicao.negocio.aplicacao.ConsultarRequisicao;
import org.springframework.stereotype.Component;

/** Camada de dados do contexto Requisição: só ela lê a tabela requisicao. */
@Component
public class ConsultarRequisicaoJpa implements ConsultarRequisicao {

    private final RequisicaoRepository requisicoes;

    public ConsultarRequisicaoJpa(RequisicaoRepository requisicoes) {
        this.requisicoes = requisicoes;
    }

    @Override
    public boolean existe(String requisicaoId) {
        return requisicaoId != null && !requisicaoId.isBlank() && requisicoes.existsById(requisicaoId.trim());
    }
}
