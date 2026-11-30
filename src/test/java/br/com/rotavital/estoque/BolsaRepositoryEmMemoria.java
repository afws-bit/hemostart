package br.com.rotavital.estoque;

import br.com.rotavital.estoque.negocio.dominio.BolsaRepository;
import br.com.rotavital.estoque.negocio.dominio.BolsaSanguinea;
import br.com.rotavital.estoque.negocio.dominio.CodigoBolsa;
import br.com.rotavital.estoque.negocio.dominio.StatusBolsa;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Implementação da porta BolsaRepository em memória, para testar domínio e casos de uso sem banco. */
public class BolsaRepositoryEmMemoria implements BolsaRepository {

    private final Map<CodigoBolsa, BolsaSanguinea> bolsas = new LinkedHashMap<>();
    private int gravacoes;

    @Override
    public Optional<BolsaSanguinea> buscar(CodigoBolsa codigo) {
        return Optional.ofNullable(bolsas.get(codigo));
    }

    @Override
    public List<BolsaSanguinea> listarDisponiveis() {
        return bolsas.values().stream()
                .filter(b -> b.status() == StatusBolsa.DISPONIVEL)
                .sorted(Comparator.comparing(b -> b.validade().data()))
                .toList();
    }

    @Override
    public void salvar(BolsaSanguinea bolsa) {
        bolsas.put(bolsa.codigo(), bolsa);
        gravacoes++;
    }

    public BolsaSanguinea obter(String codigo) {
        return buscar(new CodigoBolsa(codigo)).orElseThrow();
    }

    public int gravacoes() {
        return gravacoes;
    }
}
