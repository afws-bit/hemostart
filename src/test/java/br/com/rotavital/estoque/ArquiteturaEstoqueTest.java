package br.com.rotavital.estoque;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleName;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Regras de arquitetura da Parte 3, verificadas a cada mvn test.
 * Se alguém importar Spring ou JPA no domínio, ou fizer um contexto ler
 * a tabela de outro, o build quebra.
 */
@AnalyzeClasses(packages = "br.com.rotavital", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaEstoqueTest {

    @ArchTest
    static final ArchRule negocioNaoDependeDeFrameworkNemDasOutrasCamadas = noClasses()
            .that().resideInAnyPackage("..estoque.negocio..", "..requisicao.negocio..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta..",
                    "..apresentacao..", "..dados..",
                    "br.com.rotavital.model..", "br.com.rotavital.repository..")
            .because("o modelo de domínio e os casos de uso não dependem de controller, de banco nem de framework");

    @ArchTest
    static final ArchRule dominioNaoDependeDaAplicacao = noClasses()
            .that().resideInAPackage("..estoque.negocio.dominio..")
            .should().dependOnClassesThat().resideInAPackage("..estoque.negocio.aplicacao..")
            .because("o domínio é a camada mais interna");

    @ArchTest
    static final ArchRule apresentacaoNaoAcessaDados = noClasses()
            .that().resideInAPackage("..estoque.apresentacao..")
            .should().dependOnClassesThat().resideInAPackage("..estoque.dados..")
            .because("cada camada só usa a de baixo: o controller chama o caso de uso, não o repositório");

    @ArchTest
    static final ArchRule estoqueNaoAcessaATabelaDaRequisicao = noClasses()
            .that().resideInAPackage("..estoque..")
            .should().dependOnClassesThat(resideInAnyPackage("..requisicao.dados..", "..requisicao.apresentacao..")
                    .or(simpleName("RequisicaoRepository")))
            .because("um contexto só fala com outro pela interface pública (requisicao.negocio.aplicacao) ou por evento");
}
