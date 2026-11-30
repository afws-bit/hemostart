package br.com.rotavital.estoque.bdd;

import br.com.rotavital.estoque.BolsaRepositoryEmMemoria;
import br.com.rotavital.estoque.negocio.aplicacao.ReservarBolsa;
import br.com.rotavital.estoque.negocio.dominio.BolsaSanguinea;
import br.com.rotavital.estoque.negocio.dominio.CodigoBolsa;
import br.com.rotavital.estoque.negocio.dominio.DataValidade;
import br.com.rotavital.estoque.negocio.dominio.ReservaRecusadaException;
import br.com.rotavital.estoque.negocio.dominio.ReservaRecusadaException.Motivo;
import br.com.rotavital.estoque.negocio.dominio.StatusBolsa;
import br.com.rotavital.estoque.negocio.dominio.TipoSanguineo;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Passos do registrar_bolsa.feature. Exercitam o caso de uso ReservarBolsa e o
 * agregado BolsaSanguinea de verdade; só o banco é trocado por um repositório
 * em memória. O Cucumber cria uma instância nova desta classe a cada cenário.
 */
public class ReservarBolsaSteps {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);
    private static final String REQUISICAO_PADRAO = "REQ-001";

    private final BolsaRepositoryEmMemoria bolsas = new BolsaRepositoryEmMemoria();
    private final ReservarBolsa reservarBolsa = new ReservarBolsa(bolsas, id -> true,
            Clock.fixed(HOJE.atStartOfDay(FUSO).toInstant(), FUSO));

    private String codigoAtual;
    private TipoSanguineo receptor;
    private ReservaRecusadaException recusa;

    // ===================== Dado =====================

    @Dado("uma bolsa {string} do tipo {string} com status {string} e validade futura")
    public void bolsaComStatusEValidadeFutura(String codigo, String tipo, String status) {
        cadastrar(codigo, tipo, HOJE.plusDays(10), StatusBolsa.deRotulo(status));
    }

    @Dado("uma bolsa {string} do tipo {string} com validade anterior a hoje")
    public void bolsaVencida(String codigo, String tipo) {
        cadastrar(codigo, tipo, HOJE.minusDays(1), StatusBolsa.DISPONIVEL);
    }

    @Dado("uma bolsa {string} do tipo {string} com status {string}")
    public void bolsaComStatus(String codigo, String tipo, String status) {
        cadastrar(codigo, tipo, HOJE.plusDays(10), StatusBolsa.deRotulo(status));
    }

    @E("um receptor do tipo {string}")
    public void receptorDoTipo(String tipo) {
        receptor = TipoSanguineo.deRotulo(tipo);
    }

    // ===================== Quando =====================

    @Quando("eu reservo a bolsa {string} para a requisição {string}")
    public void reservo(String codigo, String requisicaoId) {
        reservarBolsa.executar(codigo, receptorDoCenario(codigo).rotulo(), requisicaoId);
    }

    @Quando("eu tento reservar a bolsa {string}")
    public void tentoReservar(String codigo) {
        try {
            reservarBolsa.executar(codigo, receptorDoCenario(codigo).rotulo(), REQUISICAO_PADRAO);
        } catch (ReservaRecusadaException e) {
            recusa = e;
        }
    }

    // ===================== Então =====================

    @Entao("o status da bolsa deve ser {string}")
    public void statusDeveSer(String status) {
        assertEquals(status, bolsas.obter(codigoAtual).status().rotulo());
    }

    @E("o status da bolsa deve continuar {string}")
    public void statusDeveContinuar(String status) {
        statusDeveSer(status);
    }

    @E("a bolsa deve estar vinculada à requisição {string}")
    public void vinculadaARequisicao(String requisicaoId) {
        assertEquals(requisicaoId, bolsas.obter(codigoAtual).requisicaoId().orElse(null));
    }

    @Entao("a reserva deve ser recusada por incompatibilidade")
    public void recusadaPorIncompatibilidade() {
        assertRecusa(Motivo.TIPO_INCOMPATIVEL);
    }

    @Entao("a reserva deve ser recusada por vencimento")
    public void recusadaPorVencimento() {
        assertRecusa(Motivo.BOLSA_VENCIDA);
    }

    @Entao("a reserva deve ser recusada porque a bolsa não está disponível")
    public void recusadaPorIndisponibilidade() {
        assertRecusa(Motivo.BOLSA_INDISPONIVEL);
    }

    // ===================== Apoio =====================

    private void cadastrar(String codigo, String tipo, LocalDate validade, StatusBolsa status) {
        String requisicao = status == StatusBolsa.RESERVADA ? "REQ-ANTERIOR" : null;
        bolsas.salvar(BolsaSanguinea.reconstituir(new CodigoBolsa(codigo), TipoSanguineo.deRotulo(tipo),
                new DataValidade(validade), status, requisicao));
        codigoAtual = codigo;
    }

    /** Quando o cenário não informa o receptor, usa o mesmo tipo da bolsa (sempre compatível). */
    private TipoSanguineo receptorDoCenario(String codigo) {
        return receptor != null ? receptor : bolsas.obter(codigo).tipo();
    }

    private void assertRecusa(Motivo esperado) {
        assertNotNull(recusa, "A reserva deveria ter sido recusada");
        assertEquals(esperado, recusa.motivo());
    }
}
