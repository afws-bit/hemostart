package br.com.rotavital.estoque.negocio.aplicacao;

import br.com.rotavital.estoque.negocio.dominio.BolsaRepository;
import br.com.rotavital.estoque.negocio.dominio.BolsaSanguinea;
import br.com.rotavital.estoque.negocio.dominio.TipoSanguineo;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

/**
 * Critério de aceite 5: entre as bolsas compatíveis e válidas, sugere a de
 * validade mais próxima (FEFO, First Expired, First Out). É política de
 * seleção do caso de uso, não invariante do agregado.
 */
public final class SugerirBolsaFefo {

    private static final Comparator<BolsaSanguinea> FEFO =
            Comparator.comparing((BolsaSanguinea b) -> b.validade().data())
                    .thenComparing(b -> b.codigo().valor());

    private final BolsaRepository bolsas;
    private final Clock relogio;

    public SugerirBolsaFefo(BolsaRepository bolsas, Clock relogio) {
        this.bolsas = Objects.requireNonNull(bolsas);
        this.relogio = Objects.requireNonNull(relogio);
    }

    public Optional<BolsaSanguinea> executar(String tipoReceptor) {
        TipoSanguineo receptor = TipoSanguineo.deRotulo(tipoReceptor);
        LocalDate hoje = LocalDate.now(relogio);
        return bolsas.listarDisponiveis().stream()
                .filter(b -> b.podeSerReservadaPara(receptor, hoje))
                .min(FEFO);
    }
}
