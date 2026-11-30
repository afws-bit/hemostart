package br.com.rotavital.estoque.negocio.dominio;

/** A reserva foi recusada por uma das invariantes 1 a 3 do agregado. */
public class ReservaRecusadaException extends RegraDeDominioException {

    public enum Motivo {
        /** Invariante 1: só bolsa Disponível pode ser reservada. */
        BOLSA_INDISPONIVEL,
        /** Invariante 2: bolsa vencida não pode ser reservada. */
        BOLSA_VENCIDA,
        /** Invariante 3: o tipo da bolsa deve ser compatível com o do receptor. */
        TIPO_INCOMPATIVEL
    }

    private final Motivo motivo;

    public ReservaRecusadaException(Motivo motivo, String mensagem) {
        super(mensagem);
        this.motivo = motivo;
    }

    public Motivo motivo() {
        return motivo;
    }
}
