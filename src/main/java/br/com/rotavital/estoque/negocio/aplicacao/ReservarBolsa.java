package br.com.rotavital.estoque.negocio.aplicacao;

import br.com.rotavital.estoque.negocio.dominio.BolsaRepository;
import br.com.rotavital.estoque.negocio.dominio.BolsaSanguinea;
import br.com.rotavital.estoque.negocio.dominio.CodigoBolsa;
import br.com.rotavital.estoque.negocio.dominio.TipoSanguineo;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Caso de uso da história âncora: reservar uma bolsa compatível com o receptor.
 * Orquestra: busca a bolsa, pede à raiz do agregado que reserve (as regras
 * ficam na BolsaSanguinea) e grava o resultado. Sem Spring: as dependências
 * chegam pelo construtor (estoque.EstoqueConfiguracao).
 */
public final class ReservarBolsa {

    private final BolsaRepository bolsas;
    private final ConsultaRequisicoes requisicoes;
    private final Clock relogio;

    public ReservarBolsa(BolsaRepository bolsas, ConsultaRequisicoes requisicoes, Clock relogio) {
        this.bolsas = Objects.requireNonNull(bolsas);
        this.requisicoes = Objects.requireNonNull(requisicoes);
        this.relogio = Objects.requireNonNull(relogio);
    }

    public BolsaSanguinea executar(String codigoBolsa, String tipoReceptor, String requisicaoId) {
        CodigoBolsa codigo = new CodigoBolsa(codigoBolsa);
        TipoSanguineo receptor = TipoSanguineo.deRotulo(tipoReceptor);
        if (requisicaoId == null || requisicaoId.isBlank()) {
            throw new IllegalArgumentException("A requisição é obrigatória para reservar a bolsa");
        }
        if (!requisicoes.existe(requisicaoId.trim())) {
            throw new RequisicaoNaoEncontradaException(requisicaoId);
        }
        BolsaSanguinea bolsa = bolsas.buscar(codigo)
                .orElseThrow(() -> new BolsaNaoEncontradaException(codigo));

        bolsa.reservar(receptor, requisicaoId, LocalDate.now(relogio));
        bolsas.salvar(bolsa);
        return bolsa;
    }
}
