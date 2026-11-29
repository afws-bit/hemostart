package br.com.rotavital.estoque.apresentacao;

/** Corpo do POST /api/v1/estoque/bolsas/{codigo}/reserva. */
public record ReservaRequest(String tipoReceptor, String requisicaoId) {
}
