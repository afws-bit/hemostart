package br.com.rotavital.estoque.negocio.dominio;

import br.com.rotavital.estoque.negocio.dominio.ReservaRecusadaException.Motivo;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Uma prova por invariante do agregado BolsaSanguinea (sem Spring e sem banco). */
class BolsaSanguineaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    private static BolsaSanguinea bolsa(String tipo, LocalDate validade, StatusBolsa status) {
        return BolsaSanguinea.reconstituir(new CodigoBolsa("BS-00001"), TipoSanguineo.deRotulo(tipo),
                new DataValidade(validade), status, status == StatusBolsa.RESERVADA ? "REQ-ANTERIOR" : null);
    }

    private static BolsaSanguinea disponivel(String tipo) {
        return bolsa(tipo, HOJE.plusDays(10), StatusBolsa.DISPONIVEL);
    }

    private static Motivo motivoDaRecusa(Runnable acao) {
        return assertThrows(ReservaRecusadaException.class, acao::run).motivo();
    }

    @Test
    void novaBolsaComecaDisponivelESemRequisicao() {
        BolsaSanguinea b = BolsaSanguinea.disponivel(new CodigoBolsa("BS-00001"),
                TipoSanguineo.O_NEG, new DataValidade(HOJE.plusDays(42)));
        assertEquals(StatusBolsa.DISPONIVEL, b.status());
        assertTrue(b.requisicaoId().isEmpty());
    }

    @Test
    void reservaBolsaDisponivelValidaECompativelEVinculaARequisicao() {
        BolsaSanguinea b = disponivel("O-");
        b.reservar(TipoSanguineo.A_POS, " REQ-001 ", HOJE);
        assertEquals(StatusBolsa.RESERVADA, b.status());
        assertEquals("REQ-001", b.requisicaoId().orElseThrow());
    }

    @Test
    void invariante1_bolsaJaReservadaNaoEReservadaDeNovo() {
        BolsaSanguinea b = bolsa("O-", HOJE.plusDays(10), StatusBolsa.RESERVADA);
        assertEquals(Motivo.BOLSA_INDISPONIVEL, motivoDaRecusa(() -> b.reservar(TipoSanguineo.O_NEG, "REQ-002", HOJE)));
        assertEquals("REQ-ANTERIOR", b.requisicaoId().orElseThrow());
    }

    @Test
    void invariante1_bolsaExpiradaOuDescartadaNaoEReservada() {
        for (StatusBolsa status : new StatusBolsa[]{StatusBolsa.EXPIRADA, StatusBolsa.DESCARTADA, StatusBolsa.DISTRIBUIDA}) {
            BolsaSanguinea b = bolsa("O-", HOJE.plusDays(10), status);
            assertEquals(Motivo.BOLSA_INDISPONIVEL, motivoDaRecusa(() -> b.reservar(TipoSanguineo.O_NEG, "REQ-1", HOJE)));
            assertEquals(status, b.status());
        }
    }

    @Test
    void invariante2_bolsaVencidaNaoEReservada() {
        BolsaSanguinea b = bolsa("O-", HOJE.minusDays(1), StatusBolsa.DISPONIVEL);
        assertEquals(Motivo.BOLSA_VENCIDA, motivoDaRecusa(() -> b.reservar(TipoSanguineo.O_NEG, "REQ-1", HOJE)));
        assertEquals(StatusBolsa.DISPONIVEL, b.status());
    }

    @Test
    void invariante2_noDiaDaValidadeABolsaJaEConsideradaVencida() {
        BolsaSanguinea b = bolsa("O-", HOJE, StatusBolsa.DISPONIVEL);
        assertEquals(Motivo.BOLSA_VENCIDA, motivoDaRecusa(() -> b.reservar(TipoSanguineo.O_NEG, "REQ-1", HOJE)));
    }

    @Test
    void invariante2_bolsaVencidaNaoEDistribuida() {
        BolsaSanguinea b = bolsa("O-", HOJE.minusDays(1), StatusBolsa.DISPONIVEL);
        assertThrows(RegraDeDominioException.class, () -> b.distribuir(HOJE));
        assertEquals(StatusBolsa.DISPONIVEL, b.status());
    }

    @Test
    void invariante3_tipoIncompativelERecusadoEStatusContinuaDisponivel() {
        BolsaSanguinea b = disponivel("A+");
        assertEquals(Motivo.TIPO_INCOMPATIVEL, motivoDaRecusa(() -> b.reservar(TipoSanguineo.O_NEG, "REQ-1", HOJE)));
        assertEquals(StatusBolsa.DISPONIVEL, b.status());
        assertTrue(b.requisicaoId().isEmpty());
    }

    @Test
    void reservaExigeRequisicao() {
        BolsaSanguinea b = disponivel("O-");
        assertThrows(IllegalArgumentException.class, () -> b.reservar(TipoSanguineo.O_NEG, "  ", HOJE));
        assertEquals(StatusBolsa.DISPONIVEL, b.status());
    }

    @Test
    void liberarReservaDevolveABolsaAoEstoque() {
        BolsaSanguinea b = disponivel("O-");
        b.reservar(TipoSanguineo.O_NEG, "REQ-1", HOJE);
        b.liberarReserva();
        assertEquals(StatusBolsa.DISPONIVEL, b.status());
        assertTrue(b.requisicaoId().isEmpty());
        assertThrows(RegraDeDominioException.class, b::liberarReserva);
    }

    @Test
    void distribuiBolsaReservadaUmaUnicaVez() {
        BolsaSanguinea b = disponivel("O-");
        b.reservar(TipoSanguineo.O_NEG, "REQ-1", HOJE);
        b.distribuir(HOJE);
        assertEquals(StatusBolsa.DISTRIBUIDA, b.status());
        assertThrows(RegraDeDominioException.class, () -> b.distribuir(HOJE));
        assertThrows(RegraDeDominioException.class, () -> b.descartar("Responsável Técnico"));
    }

    @Test
    void descarteExigeResponsavelEAconteceUmaVez() {
        BolsaSanguinea b = disponivel("O-");
        assertThrows(IllegalArgumentException.class, () -> b.descartar(" "));
        b.descartar("Responsável Técnico");
        assertEquals(StatusBolsa.DESCARTADA, b.status());
        assertThrows(RegraDeDominioException.class, () -> b.descartar("Responsável Técnico"));
        assertThrows(RegraDeDominioException.class, () -> b.distribuir(HOJE));
    }

    @Test
    void podeSerReservadaParaConsultaSemAlterarEstado() {
        BolsaSanguinea b = disponivel("O-");
        assertTrue(b.podeSerReservadaPara(TipoSanguineo.AB_POS, HOJE));
        assertFalse(b.podeSerReservadaPara(TipoSanguineo.AB_POS, HOJE.plusDays(10)));
        assertEquals(StatusBolsa.DISPONIVEL, b.status());
    }

        // Glossário, termo 9: "Uso Prioritário" = alerta de bolsa com 5 dias ou menos para vencer.

    @Test
    void usoPrioritario_bolsaDisponivelComCincoDiasOuMenosParaVencer() {
        assertTrue(bolsa("O-", HOJE.plusDays(5), StatusBolsa.DISPONIVEL).emUsoPrioritario(HOJE));
        assertTrue(bolsa("O-", HOJE.plusDays(1), StatusBolsa.DISPONIVEL).emUsoPrioritario(HOJE));
    }

    @Test
    void usoPrioritario_naoValeComMaisDeCincoDias() {
        assertFalse(bolsa("O-", HOJE.plusDays(6), StatusBolsa.DISPONIVEL).emUsoPrioritario(HOJE));
    }

    @Test
    void usoPrioritario_naoValeParaBolsaVencidaOuForaDoEstoque() {
        assertFalse(bolsa("O-", HOJE, StatusBolsa.DISPONIVEL).emUsoPrioritario(HOJE));
        assertFalse(bolsa("O-", HOJE.plusDays(3), StatusBolsa.RESERVADA).emUsoPrioritario(HOJE));
        assertFalse(bolsa("O-", HOJE.plusDays(3), StatusBolsa.DESCARTADA).emUsoPrioritario(HOJE));
    }
    
    @Test
    void objetosDeValorRecusamDadosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new CodigoBolsa("123"));
        assertThrows(IllegalArgumentException.class, () -> TipoSanguineo.deRotulo("C+"));
        assertThrows(NullPointerException.class, () -> new DataValidade(null));
        assertEquals("BS-00007", new CodigoBolsa(" BS-00007 ").valor());
        assertEquals(StatusBolsa.RESERVADA, StatusBolsa.deRotulo("Reservada"));
    }
}
