package br.com.rotavital.estoque.apresentacao;

import br.com.rotavital.dto.api.ErroResponse;
import br.com.rotavital.estoque.negocio.aplicacao.BolsaNaoEncontradaException;
import br.com.rotavital.estoque.negocio.aplicacao.RequisicaoNaoEncontradaException;
import br.com.rotavital.estoque.negocio.dominio.RegraDeDominioException;
import br.com.rotavital.estoque.negocio.dominio.ReservaRecusadaException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Traduz as exceções do domínio e da aplicação do Estoque para HTTP,
 * no mesmo formato de erro (ErroResponse) do resto da API /api/v1.
 */
@RestControllerAdvice(basePackageClasses = EstoqueApiErros.class)
public class EstoqueApiErros {

    @ExceptionHandler(ReservaRecusadaException.class)
    public ResponseEntity<ErroResponse> reservaRecusada(ReservaRecusadaException e, HttpServletRequest req) {
        return erro(HttpStatus.CONFLICT, e.getMessage(), req, List.of("motivo: " + e.motivo()));
    }

    @ExceptionHandler(RegraDeDominioException.class)
    public ResponseEntity<ErroResponse> regraDeDominio(RegraDeDominioException e, HttpServletRequest req) {
        return erro(HttpStatus.CONFLICT, e.getMessage(), req, List.of());
    }

    @ExceptionHandler({BolsaNaoEncontradaException.class, RequisicaoNaoEncontradaException.class})
    public ResponseEntity<ErroResponse> naoEncontrado(RuntimeException e, HttpServletRequest req) {
        return erro(HttpStatus.NOT_FOUND, e.getMessage(), req, List.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> dadosInvalidos(IllegalArgumentException e, HttpServletRequest req) {
        return erro(HttpStatus.BAD_REQUEST, e.getMessage(), req, List.of());
    }

    private static ResponseEntity<ErroResponse> erro(HttpStatus status, String mensagem,
                                                     HttpServletRequest req, List<String> detalhes) {
        return ResponseEntity.status(status).body(new ErroResponse(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), mensagem, req.getRequestURI(), detalhes));
    }
}
