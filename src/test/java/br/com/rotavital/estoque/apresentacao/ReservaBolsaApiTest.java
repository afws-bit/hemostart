package br.com.rotavital.estoque.apresentacao;

import br.com.rotavital.model.BolsaSangue;
import br.com.rotavital.model.Doador;
import br.com.rotavital.model.Hospital;
import br.com.rotavital.model.StatusBolsa;
import br.com.rotavital.repository.BolsaSangueRepository;
import br.com.rotavital.repository.DoadorRepository;
import br.com.rotavital.repository.HospitalRepository;
import br.com.rotavital.service.EstoqueService;
import br.com.rotavital.service.RequisicaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integração das três camadas do contexto Estoque: controller → caso de uso →
 * agregado → adaptador JPA → banco H2. Confere que a reserva fica gravada.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservaBolsaApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private DoadorRepository doadorRepository;
    @Autowired private HospitalRepository hospitalRepository;
    @Autowired private BolsaSangueRepository bolsaRepository;
    @Autowired private EstoqueService estoqueService;
    @Autowired private RequisicaoService requisicaoService;

    private String coletarBolsa(String cpf, String tipo) {
        Doador d = new Doador();
        d.setNome("Doador " + cpf);
        d.setCpf(cpf);
        d.setDataNascimento(LocalDate.now().minusYears(30));
        d.setSexo("M");
        d.setTipoSanguineo(tipo);
        d.setPeso(80);
        d = doadorRepository.save(d);
        return estoqueService.registrarColeta(d.getId(), "Concentrado de Hemácias", 450).getCodigo();
    }

    private String criarRequisicao(String cnpj, String tipo) {
        Hospital h = new Hospital();
        h.setRazaoSocial("Hospital " + cnpj);
        h.setCnpj(cnpj);
        h.setAtivo(true);
        hospitalRepository.save(h);
        return requisicaoService.criarRequisicao(cnpj, tipo, 1, false).getId();
    }

    private ResultActions reservar(String codigo, String tipoReceptor, String requisicaoId) throws Exception {
        return mockMvc.perform(post("/api/v1/estoque/bolsas/" + codigo + "/reserva")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tipoReceptor\":\"" + tipoReceptor + "\",\"requisicaoId\":\"" + requisicaoId + "\"}"));
    }

    @Test
    void reservaCompativelRetorna200EGravaNoBanco() throws Exception {
        String codigo = coletarBolsa("70070070001", "O-");
        String requisicao = criarRequisicao("70070070000101", "A+");

        reservar(codigo, "A+", requisicao)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(codigo))
                .andExpect(jsonPath("$.status").value("Reservada"))
                .andExpect(jsonPath("$.requisicaoId").value(requisicao));

        BolsaSangue gravada = bolsaRepository.findById(codigo).orElseThrow();
        assertEquals(StatusBolsa.RESERVADA, gravada.getStatus());
        assertEquals(requisicao, gravada.getRequisicaoId());
    }

    @Test
    void segundaReservaDaMesmaBolsaRetorna409() throws Exception {
        String codigo = coletarBolsa("70070070002", "O-");
        String requisicao = criarRequisicao("70070070000102", "O-");

        reservar(codigo, "O-", requisicao).andExpect(status().isOk());
        reservar(codigo, "O-", requisicao)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detalhes[0]").value("motivo: BOLSA_INDISPONIVEL"));
    }

    @Test
    void tipoIncompativelRetorna409EBolsaContinuaDisponivel() throws Exception {
        String codigo = coletarBolsa("70070070003", "A+");
        String requisicao = criarRequisicao("70070070000103", "O-");

        reservar(codigo, "O-", requisicao)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detalhes[0]").value("motivo: TIPO_INCOMPATIVEL"));

        assertEquals(StatusBolsa.DISPONIVEL, bolsaRepository.findById(codigo).orElseThrow().getStatus());
    }

    @Test
    void bolsaOuRequisicaoInexistentesRetornam404() throws Exception {
        String codigo = coletarBolsa("70070070004", "O-");
        String requisicao = criarRequisicao("70070070000104", "O-");

        reservar("BS-99999", "O-", requisicao).andExpect(status().isNotFound());
        reservar(codigo, "O-", "nao-existe").andExpect(status().isNotFound());
    }

    @Test
    void tipoInvalidoRetorna400() throws Exception {
        String codigo = coletarBolsa("70070070005", "O-");
        String requisicao = criarRequisicao("70070070000105", "O-");

        reservar(codigo, "X+", requisicao)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Tipo sanguíneo inválido: X+"));
    }

    @Test
    void sugestaoFefoDevolveBolsaDisponivelCompativel() throws Exception {
        coletarBolsa("70070070006", "O-");

        mockMvc.perform(get("/api/v1/estoque/sugestao-fefo").param("tipoReceptor", "AB+"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Disponível"));
    }
}
