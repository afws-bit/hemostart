package br.com.rotavital.estoque;

import br.com.rotavital.estoque.negocio.aplicacao.ConsultaRequisicoes;
import br.com.rotavital.estoque.negocio.aplicacao.ReservarBolsa;
import br.com.rotavital.estoque.negocio.aplicacao.SugerirBolsaFefo;
import br.com.rotavital.estoque.negocio.dominio.BolsaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Ponto de montagem do contexto Estoque: é o único lugar que liga o Spring aos
 * casos de uso. A camada de negócio continua sem nenhuma anotação de framework.
 */
@Configuration
public class EstoqueConfiguracao {

    private static final Clock RELOGIO = Clock.systemDefaultZone();

    @Bean
    public ReservarBolsa reservarBolsa(BolsaRepository bolsas, ConsultaRequisicoes requisicoes) {
        return new ReservarBolsa(bolsas, requisicoes, RELOGIO);
    }

    @Bean
    public SugerirBolsaFefo sugerirBolsaFefo(BolsaRepository bolsas) {
        return new SugerirBolsaFefo(bolsas, RELOGIO);
    }
}
