package br.com.rotavital.estoque.negocio.dominio;

import java.util.regex.Pattern;

/** Objeto de valor: identidade da bolsa no formato BS-00001. */
public record CodigoBolsa(String valor) {

    private static final Pattern FORMATO = Pattern.compile("BS-\\d{5,}");

    public CodigoBolsa {
        if (valor == null || !FORMATO.matcher(valor.trim()).matches()) {
            throw new IllegalArgumentException("Código de bolsa inválido: " + valor);
        }
        valor = valor.trim();
    }

    @Override
    public String toString() {
        return valor;
    }
}
