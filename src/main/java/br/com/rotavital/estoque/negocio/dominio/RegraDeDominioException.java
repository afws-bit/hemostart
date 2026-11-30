package br.com.rotavital.estoque.negocio.dominio;

/** Uma operação violaria uma invariante do agregado BolsaSanguinea. */
public class RegraDeDominioException extends RuntimeException {

    public RegraDeDominioException(String mensagem) {
        super(mensagem);
    }
}
