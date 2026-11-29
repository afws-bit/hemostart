package br.com.rotavital.estoque.negocio.dominio;

import br.com.rotavital.aed.MatrizCompatibilidade;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A regra ABO/Rh do domínio deve dar o mesmo resultado que a matriz 8x8 da AED,
 * que o sistema já usava. Confere os 64 pares doador × receptor.
 */
class TipoSanguineoTest {

    @Test
    void regraDoDominioConfereComAMatrizDaAedNos64Pares() {
        for (TipoSanguineo doador : TipoSanguineo.values()) {
            for (TipoSanguineo receptor : TipoSanguineo.values()) {
                assertEquals(MatrizCompatibilidade.compativel(doador.rotulo(), receptor.rotulo()),
                        doador.podeDoarPara(receptor), doador + " → " + receptor);
            }
        }
    }

    @Test
    void doadorUniversalEReceptorUniversal() {
        for (TipoSanguineo t : TipoSanguineo.values()) {
            assertTrue(TipoSanguineo.O_NEG.podeDoarPara(t));
            assertTrue(t.podeDoarPara(TipoSanguineo.AB_POS));
        }
    }

    @Test
    void leRotuloSemDiferenciarMaiusculas() {
        assertEquals(TipoSanguineo.AB_NEG, TipoSanguineo.deRotulo(" ab- "));
    }
}
