package br.com.rotavital.estoque.negocio.dominio;

import java.util.Arrays;

/**
 * Objeto de valor: tipo sanguíneo (grupo ABO + fator Rh) e a regra de
 * compatibilidade transfusional de concentrado de hemácias.
 *
 * Regra: o grupo ABO do doador é O, igual ao do receptor, ou o receptor é AB;
 * e o doador Rh+ só doa para receptor Rh+.
 */
public enum TipoSanguineo {

    A_POS("A+"), A_NEG("A-"), B_POS("B+"), B_NEG("B-"),
    AB_POS("AB+"), AB_NEG("AB-"), O_POS("O+"), O_NEG("O-");

    private final String rotulo;

    TipoSanguineo(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }

    private String grupoAbo() {
        return rotulo.substring(0, rotulo.length() - 1);
    }

    private boolean rhPositivo() {
        return rotulo.endsWith("+");
    }

    /** Invariante 3: a bolsa deste tipo pode ser transfundida no receptor? */
    public boolean podeDoarPara(TipoSanguineo receptor) {
        boolean aboCompativel = grupoAbo().equals("O")
                || grupoAbo().equals(receptor.grupoAbo())
                || receptor.grupoAbo().equals("AB");
        boolean rhCompativel = !rhPositivo() || receptor.rhPositivo();
        return aboCompativel && rhCompativel;
    }

    public static TipoSanguineo deRotulo(String rotulo) {
        String procurado = rotulo == null ? "" : rotulo.trim();
        return Arrays.stream(values())
                .filter(t -> t.rotulo.equalsIgnoreCase(procurado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tipo sanguíneo inválido: " + rotulo));
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
