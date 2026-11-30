package br.com.rotavital.estoque.apresentacao;

import br.com.rotavital.estoque.negocio.aplicacao.ReservarBolsa;
import br.com.rotavital.estoque.negocio.aplicacao.SugerirBolsaFefo;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Camada de apresentação do contexto Estoque: recebe HTTP, chama o caso de uso
 * e devolve JSON. Não tem regra de negócio. A transação começa aqui, na borda,
 * para que os casos de uso fiquem livres de framework.
 */
@RestController
@RequestMapping("/api/v1/estoque")
public class ReservaBolsaController {

    private final ReservarBolsa reservarBolsa;
    private final SugerirBolsaFefo sugerirBolsaFefo;

    public ReservaBolsaController(ReservarBolsa reservarBolsa, SugerirBolsaFefo sugerirBolsaFefo) {
        this.reservarBolsa = reservarBolsa;
        this.sugerirBolsaFefo = sugerirBolsaFefo;
    }

    /** História âncora: reservar a bolsa {codigo} para uma requisição. */
    @PostMapping("/bolsas/{codigo}/reserva")
    @Transactional
    public BolsaView reservar(@PathVariable String codigo, @RequestBody ReservaRequest corpo) {
        return BolsaView.de(reservarBolsa.executar(codigo, corpo.tipoReceptor(), corpo.requisicaoId()));
    }

    /** Critério 5: bolsa compatível e válida de validade mais próxima (FEFO). 204 se não houver. */
    @GetMapping("/sugestao-fefo")
    @Transactional(readOnly = true)
    public ResponseEntity<BolsaView> sugerir(@RequestParam String tipoReceptor) {
        return sugerirBolsaFefo.executar(tipoReceptor)
                .map(BolsaView::de)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
