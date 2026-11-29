package br.com.rotavital.estoque.negocio.aplicacao;

import br.com.rotavital.estoque.BolsaRepositoryEmMemoria;
import br.com.rotavital.estoque.negocio.dominio.BolsaSanguinea;
import br.com.rotavital.estoque.negocio.dominio.CodigoBolsa;
import br.com.rotavital.estoque.negocio.dominio.DataValidade;
import br.com.rotavital.estoque.negocio.dominio.ReservaRecusadaException;
import br.com.rotavital.estoque.negocio.dominio.StatusBolsa;
import br.com.rotavital.estoque.negocio.dominio.TipoSanguineo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Casos de uso do Estoque com repositório em memória e relógio fixo. */
class ReservarBolsaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);
    private static final Clock RELOGIO = Clock.fixed(HOJE.atStartOfDay(ZoneId.of("America/Sao_Paulo")).toInstant(),
            ZoneId.of("America/Sao_Paulo"));

    private BolsaRepositoryEmMemoria bolsas;
    private ReservarBolsa reservar;
    private SugerirBolsaFefo sugerir;

    @BeforeEach
    void preparar() {
        bolsas = new BolsaRepositoryEmMemoria();
        Set<String> requisicoesExistentes = Set.of("REQ-001");
        reservar = new ReservarBolsa(bolsas, requisicoesExistentes::contains, RELOGIO);
        sugerir = new SugerirBolsaFefo(bolsas, RELOGIO);
    }

    private void cadastrar(String codigo, String tipo, int diasParaVencer) {
        bolsas.salvar(BolsaSanguinea.disponivel(new CodigoBolsa(codigo), TipoSanguineo.deRotulo(tipo),
                new DataValidade(HOJE.plusDays(diasParaVencer))));
    }

    @Test
    void reservaEGravaABolsa() {
        cadastrar("BS-00001", "O-", 10);
        int antes = bolsas.gravacoes();

        BolsaSanguinea b = reservar.executar("BS-00001", "A+", "REQ-001");

        assertEquals(StatusBolsa.RESERVADA, b.status());
        assertEquals(StatusBolsa.RESERVADA, bolsas.obter("BS-00001").status());
        assertEquals(antes + 1, bolsas.gravacoes());
    }

    @Test
    void reservaRecusadaNaoGravaNada() {
        cadastrar("BS-00002", "A+", 10);
        int antes = bolsas.gravacoes();

        assertThrows(ReservaRecusadaException.class, () -> reservar.executar("BS-00002", "O-", "REQ-001"));

        assertEquals(antes, bolsas.gravacoes());
        assertEquals(StatusBolsa.DISPONIVEL, bolsas.obter("BS-00002").status());
    }

    @Test
    void bolsaInexistente() {
        assertThrows(BolsaNaoEncontradaException.class, () -> reservar.executar("BS-09999", "A+", "REQ-001"));
    }

    @Test
    void requisicaoInexistentePelaAcl() {
        cadastrar("BS-00003", "O-", 10);
        assertThrows(RequisicaoNaoEncontradaException.class, () -> reservar.executar("BS-00003", "A+", "REQ-404"));
        assertEquals(StatusBolsa.DISPONIVEL, bolsas.obter("BS-00003").status());
    }

    @Test
    void dadosInvalidosNaEntrada() {
        assertThrows(IllegalArgumentException.class, () -> reservar.executar("XX", "A+", "REQ-001"));
        assertThrows(IllegalArgumentException.class, () -> reservar.executar("BS-00001", "Z", "REQ-001"));
        assertThrows(IllegalArgumentException.class, () -> reservar.executar("BS-00001", "A+", " "));
    }

    @Test
    void fefoSugereACompativelEValidaQueVenceAntes() {
        cadastrar("BS-00010", "O-", 20);
        cadastrar("BS-00011", "O-", 3);
        cadastrar("BS-00012", "A+", 1);   // vence antes, mas é incompatível com O-
        cadastrar("BS-00013", "O-", 0);   // vence hoje: já é considerada vencida

        assertEquals("BS-00011", sugerir.executar("O-").orElseThrow().codigo().valor());
        assertEquals("BS-00012", sugerir.executar("AB+").orElseThrow().codigo().valor());
    }

    @Test
    void fefoSemBolsaCompativel() {
        cadastrar("BS-00020", "A+", 5);
        assertTrue(sugerir.executar("O-").isEmpty());
    }
}
