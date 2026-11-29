package br.com.rotavital.estoque.negocio.dominio;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

/**
 * Raiz do agregado do contexto Estoque (core).
 *
 * Invariantes protegidas (docs/arquitetura/modelo-tatico.md):
 * 1. Só uma bolsa Disponível pode ser reservada.
 * 2. Uma bolsa vencida não pode ser reservada nem distribuída.
 * 3. O tipo da bolsa deve ser compatível com o do receptor (ABO/Rh).
 * 4. Somente a raiz altera o status: não há setters, e o estado só muda
 *    pelos métodos de negócio abaixo.
 *
 * Classe Java pura: não conhece Spring, JPA nem controller.
 */
public final class BolsaSanguinea {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CodigoBolsa codigo;
    private final TipoSanguineo tipo;
    private final DataValidade validade;
    private StatusBolsa status;
    private String requisicaoId;

    private BolsaSanguinea(CodigoBolsa codigo, TipoSanguineo tipo, DataValidade validade,
                           StatusBolsa status, String requisicaoId) {
        this.codigo = Objects.requireNonNull(codigo, "O código da bolsa é obrigatório");
        this.tipo = Objects.requireNonNull(tipo, "O tipo sanguíneo é obrigatório");
        this.validade = Objects.requireNonNull(validade, "A validade é obrigatória");
        this.status = Objects.requireNonNull(status, "O status é obrigatório");
        this.requisicaoId = semTexto(requisicaoId) ? null : requisicaoId.trim();
    }

    /** Bolsa recém-registrada no estoque: começa Disponível e sem requisição. */
    public static BolsaSanguinea disponivel(CodigoBolsa codigo, TipoSanguineo tipo, DataValidade validade) {
        return new BolsaSanguinea(codigo, tipo, validade, StatusBolsa.DISPONIVEL, null);
    }

    /** Recria a bolsa a partir do que está gravado (usado pelo repositório). */
    public static BolsaSanguinea reconstituir(CodigoBolsa codigo, TipoSanguineo tipo, DataValidade validade,
                                              StatusBolsa status, String requisicaoId) {
        return new BolsaSanguinea(codigo, tipo, validade, status, requisicaoId);
    }

    // ===================== Comportamentos da raiz =====================

    /** História âncora: reservar uma bolsa compatível para uma requisição (invariantes 1 a 3). */
    public void reservar(TipoSanguineo receptor, String requisicaoId, LocalDate hoje) {
        Objects.requireNonNull(receptor, "O tipo do receptor é obrigatório");
        Objects.requireNonNull(hoje, "A data de hoje é obrigatória");
        if (semTexto(requisicaoId)) {
            throw new IllegalArgumentException("A requisição é obrigatória para reservar a bolsa");
        }
        if (status != StatusBolsa.DISPONIVEL) {
            throw new ReservaRecusadaException(ReservaRecusadaException.Motivo.BOLSA_INDISPONIVEL,
                    "Bolsa " + codigo + " não está disponível (status: " + status + ")");
        }
        if (validade.vencidaEm(hoje)) {
            throw new ReservaRecusadaException(ReservaRecusadaException.Motivo.BOLSA_VENCIDA,
                    "Bolsa " + codigo + " está vencida (validade: " + validade.data().format(DATA_BR) + ")");
        }
        if (!tipo.podeDoarPara(receptor)) {
            throw new ReservaRecusadaException(ReservaRecusadaException.Motivo.TIPO_INCOMPATIVEL,
                    "Bolsa " + codigo + " do tipo " + tipo + " é incompatível com receptor " + receptor);
        }
        this.status = StatusBolsa.RESERVADA;
        this.requisicaoId = requisicaoId.trim();
    }

    /** Compensação da saga: o despacho falhou e a bolsa volta para o estoque. */
    public void liberarReserva() {
        if (status != StatusBolsa.RESERVADA) {
            throw new RegraDeDominioException("Só uma bolsa Reservada pode ter a reserva liberada");
        }
        this.status = StatusBolsa.DISPONIVEL;
        this.requisicaoId = null;
    }

    /** Saída da bolsa para o hospital (invariante 2: bolsa vencida não sai). */
    public void distribuir(LocalDate hoje) {
        Objects.requireNonNull(hoje, "A data de hoje é obrigatória");
        if (status == StatusBolsa.DISTRIBUIDA) {
            throw new RegraDeDominioException("Bolsa " + codigo + " já foi distribuída");
        }
        if (status != StatusBolsa.DISPONIVEL && status != StatusBolsa.RESERVADA) {
            throw new RegraDeDominioException("Bolsa " + status + " não pode ser distribuída");
        }
        if (validade.vencidaEm(hoje)) {
            throw new RegraDeDominioException("Bolsa " + codigo + " está vencida e não pode ser distribuída");
        }
        this.status = StatusBolsa.DISTRIBUIDA;
    }

    /** Descarte confirmado pelo responsável técnico. */
    public void descartar(String responsavel) {
        if (semTexto(responsavel)) {
            throw new IllegalArgumentException("Informe o responsável pelo descarte");
        }
        if (status == StatusBolsa.DESCARTADA) {
            throw new RegraDeDominioException("Bolsa " + codigo + " já foi descartada");
        }
        if (status == StatusBolsa.DISTRIBUIDA) {
            throw new RegraDeDominioException("Bolsa já distribuída não pode ser descartada");
        }
        this.status = StatusBolsa.DESCARTADA;
    }

    /** Uso Prioritário (glossário): bolsa disponível com 5 dias ou menos para vencer. */
    public boolean emUsoPrioritario(LocalDate hoje) {
        return status == StatusBolsa.DISPONIVEL && !validade.vencidaEm(hoje) && validade.diasRestantes(hoje) <= 5;
    }
    
    /** Consulta sem efeito colateral, usada pela sugestão FEFO. */
    public boolean podeSerReservadaPara(TipoSanguineo receptor, LocalDate hoje) {
        return status == StatusBolsa.DISPONIVEL && !validade.vencidaEm(hoje) && tipo.podeDoarPara(receptor);
    }

    // ===================== Leitura (sem setters) =====================

    public CodigoBolsa codigo() { return codigo; }
    public TipoSanguineo tipo() { return tipo; }
    public DataValidade validade() { return validade; }
    public StatusBolsa status() { return status; }
    public Optional<String> requisicaoId() { return Optional.ofNullable(requisicaoId); }

    private static boolean semTexto(String texto) {
        return texto == null || texto.isBlank();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof BolsaSanguinea outra && codigo.equals(outra.codigo));
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return "BolsaSanguinea[" + codigo + ", " + tipo + ", " + status + "]";
    }
}