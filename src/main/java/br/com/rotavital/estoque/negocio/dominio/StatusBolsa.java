package br.com.rotavital.estoque.negocio.dominio;

import java.util.Arrays;

/** Objeto de valor: estado da bolsa no ciclo de vida do estoque. */
public enum StatusBolsa {

    DISPONIVEL("Disponível"),
    RESERVADA("Reservada"),
    DISTRIBUIDA("Distribuída"),
    EXPIRADA("Expirada"),
    DESCARTADA("Descartada");

    private final String rotulo;

    StatusBolsa(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }

    public static StatusBolsa deRotulo(String rotulo) {
        String procurado = rotulo == null ? "" : rotulo.trim();
        return Arrays.stream(values())
                .filter(s -> s.rotulo.equalsIgnoreCase(procurado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Status de bolsa inválido: " + rotulo));
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
