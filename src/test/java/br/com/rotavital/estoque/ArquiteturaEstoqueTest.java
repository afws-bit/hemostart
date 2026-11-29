package br.com.rotavital.estoque;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Regra de dependência da arquitetura em camadas, verificada a cada mvn test.
 * Se alguém importar Spring ou JPA no domínio, o build quebra.
 */
@AnalyzeClasses(packages = "br.com.rotavital.estoque", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaEstoqueTest {

    @ArchTest
    static final ArchRule negocioNaoDependeDeFrameworkNemDasOutrasCamadas = noClasses()
            .that().resideInAPackage("..estoque.negocio..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta..",
                    "..estoque.apresentacao..", "..estoque.dados..",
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
}
