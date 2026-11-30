package br.com.rotavital.estoque.dados;

import br.com.rotavital.estoque.negocio.dominio.BolsaRepository;
import br.com.rotavital.estoque.negocio.dominio.BolsaSanguinea;
import br.com.rotavital.estoque.negocio.dominio.CodigoBolsa;
import br.com.rotavital.estoque.negocio.dominio.DataValidade;
import br.com.rotavital.estoque.negocio.dominio.StatusBolsa;
import br.com.rotavital.estoque.negocio.dominio.TipoSanguineo;
import br.com.rotavital.model.BolsaSangue;
import br.com.rotavital.model.Requisicao;
import br.com.rotavital.repository.BolsaSangueRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador da camada de dados: implementa a porta BolsaRepository do domínio
 * usando o Spring Data JPA. Traduz entre o agregado BolsaSanguinea (domínio puro)
 * e a entidade JPA BolsaSangue, que passa a ser o modelo de persistência da
 * tabela bolsa_sangue. A tabela e os dados de produção não mudam.
 *
 * Este adaptador só lê e grava a tabela do Estoque (bolsa_sangue). A coluna
 * requisicao_id, herdada do monolito, é preenchida com uma referência
 * (EntityManager.getReference), sem consultar a tabela da Requisição; quem
 * confirma que a requisição existe é a interface pública do contexto Requisição.
 */
@Component
public class BolsaRepositoryJpa implements BolsaRepository {

    private final BolsaSangueRepository jpa;

    @PersistenceContext
    private EntityManager entityManager;

    public BolsaRepositoryJpa(BolsaSangueRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<BolsaSanguinea> buscar(CodigoBolsa codigo) {
        return jpa.findById(codigo.valor()).map(BolsaRepositoryJpa::paraAgregado);
    }

    @Override
    public List<BolsaSanguinea> listarDisponiveis() {
        return jpa.findByStatusOrderByDataValidadeAsc(br.com.rotavital.model.StatusBolsa.DISPONIVEL)
                .stream()
                .map(BolsaRepositoryJpa::paraAgregado)
                .toList();
    }

    @Override
    public void salvar(BolsaSanguinea bolsa) {
        BolsaSangue entidade = jpa.findById(bolsa.codigo().valor())
                .orElseThrow(() -> new IllegalStateException("Bolsa " + bolsa.codigo() + " não existe no banco"));
        Requisicao requisicao = bolsa.requisicaoId()
                .map(id -> entityManager.getReference(Requisicao.class, id))
                .orElse(null);
        entidade.setStatus(statusParaPersistencia(bolsa.status()));
        entidade.vincularRequisicao(requisicao);
        jpa.save(entidade);
    }

    static BolsaSanguinea paraAgregado(BolsaSangue e) {
        return BolsaSanguinea.reconstituir(
                new CodigoBolsa(e.getCodigo()),
                TipoSanguineo.deRotulo(e.getTipoSanguineo()),
                new DataValidade(e.getDataValidade()),
                statusDoDominio(e.getStatus()),
                e.getRequisicaoId());
    }

    static StatusBolsa statusDoDominio(br.com.rotavital.model.StatusBolsa status) {
        return switch (status) {
            case DISPONIVEL -> StatusBolsa.DISPONIVEL;
            case RESERVADA -> StatusBolsa.RESERVADA;
            case DISTRIBUIDA -> StatusBolsa.DISTRIBUIDA;
            case VENCIDA -> StatusBolsa.EXPIRADA;
            case DESCARTADA -> StatusBolsa.DESCARTADA;
        };
    }

    static br.com.rotavital.model.StatusBolsa statusParaPersistencia(StatusBolsa status) {
        return switch (status) {
            case DISPONIVEL -> br.com.rotavital.model.StatusBolsa.DISPONIVEL;
            case RESERVADA -> br.com.rotavital.model.StatusBolsa.RESERVADA;
            case DISTRIBUIDA -> br.com.rotavital.model.StatusBolsa.DISTRIBUIDA;
            case EXPIRADA -> br.com.rotavital.model.StatusBolsa.VENCIDA;
            case DESCARTADA -> br.com.rotavital.model.StatusBolsa.DESCARTADA;
        };
    }
}
