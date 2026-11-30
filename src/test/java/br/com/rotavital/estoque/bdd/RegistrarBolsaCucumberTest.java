package br.com.rotavital.estoque.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * BDD: executa src/test/resources/features/registrar_bolsa.feature (os 4 cenários da
 * história âncora) junto com o mvn test. Relatório em target/cucumber/registrar_bolsa.html.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/registrar_bolsa.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "br.com.rotavital.estoque.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/cucumber/registrar_bolsa.html, junit:target/cucumber/registrar_bolsa.xml")
public class RegistrarBolsaCucumberTest {
}
