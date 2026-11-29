package br.com.rotavital.estoque.negocio.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Objeto de valor: data de validade da bolsa.
 * A bolsa é considerada vencida a partir do dia da validade, a mesma regra
 * que o ValidadeScheduler usa para marcar bolsas vencidas no estoque.
 */
public record DataValidade(LocalDate data) {

    /** Glossário, termo 9: alerta de Uso Prioritário com 5 dias ou menos para vencer (HU07). */
    public static final int DIAS_USO_PRIORITARIO = 5;

    public DataValidade {
        Objects.requireNonNull(data, "A data de validade é obrigatória");
    }

    /** Invariante 2: vencida no dia da validade ou depois dele. */
    public boolean vencidaEm(LocalDate hoje) {
        return !data.isAfter(hoje);
    }

    public long diasRestantes(LocalDate hoje) {
        return ChronoUnit.DAYS.between(hoje, data);
    }

    /** Ainda válida, mas vence em até DIAS_USO_PRIORITARIO dias. */
    public boolean exigeUsoPrioritario(LocalDate hoje) {
        return !vencidaEm(hoje) && diasRestantes(hoje) <= DIAS_USO_PRIORITARIO;
    }
}