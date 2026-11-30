package br.com.rotavital.estoque.negocio.dominio;

import java.util.List;
import java.util.Optional;

/**
 * Porta de saída do domínio: como o Estoque guarda e recupera bolsas.
 * A interface fica no domínio; a implementação JPA fica na camada de dados
 * (estoque.dados.BolsaRepositoryJpa). Assim o domínio não depende do banco.
 */
public interface BolsaRepository {

    Optional<BolsaSanguinea> buscar(CodigoBolsa codigo);

    /** Bolsas com status Disponível, da validade mais próxima para a mais distante. */
    List<BolsaSanguinea> listarDisponiveis();

    void salvar(BolsaSanguinea bolsa);
}
