package br.com.rotavital.estoque.apresentacao;

import br.com.rotavital.estoque.negocio.dominio.BolsaSanguinea;

import java.time.LocalDate;

/** Resposta da API do Estoque: o agregado nunca sai direto pela borda. */
public record BolsaView(String codigo, String tipoSanguineo, String status,
                        LocalDate validade, String requisicaoId) {

    public static BolsaView de(BolsaSanguinea bolsa) {
        return new BolsaView(
                bolsa.codigo().valor(),
                bolsa.tipo().rotulo(),
                bolsa.status().rotulo(),
                bolsa.validade().data(),
                bolsa.requisicaoId().orElse(null));
    }
}
