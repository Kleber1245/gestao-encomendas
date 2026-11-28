package br.com.encomendas.internal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EndpointsEncomendaTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void servePainelWebNaRotaInicial() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test
    void configuraConfirmaEConsultaEncomendaPelaApi() throws Exception {
        String cliente = mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Cliente Teste","telefone":"11999990000","email":"teste@example.com",
                                 "tipo":"PESSOA_FISICA"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String clienteId = cliente.replaceAll(".*\"id\":(\\d+).*", "$1");

        String funcionario = mvc.perform(post("/funcionarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Atendente Teste\",\"setor\":\"ATENDIMENTO\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String funcionarioId = funcionario.replaceAll(".*\"id\":(\\d+).*", "$1");

        String operador = mvc.perform(post("/funcionarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Operador Teste\",\"setor\":\"PRODUCAO\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String operadorId = operador.replaceAll(".*\"id\":(\\d+).*", "$1");

        String administrador = mvc.perform(post("/funcionarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Admin Teste\",\"setor\":\"ADMINISTRACAO\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String administradorId = administrador.replaceAll(".*\"id\":(\\d+).*", "$1");

        String produto = mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Produto Teste","descricao":"Item personalizado",
                                 "precoBase":25.00,"pontosCapacidade":2}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String produtoId = produto.replaceAll(".*\"id\":(\\d+).*", "$1");

        String encomenda = mvc.perform(post("/encomendas").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":%s,"atendenteId":%s,"canalOrigem":"WHATSAPP",
                                 "ocasiao":"ANIVERSARIO","especificacaoInicial":"Arte floral azul"}
                                """.formatted(clienteId, funcionarioId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andReturn().getResponse().getContentAsString();
        String encomendaId = encomenda.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(post("/encomendas/" + encomendaId + "/configuracao-inicial")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"produtoId":%s,"quantidade":2,"personalizacao":"Nome gravado",
                                 "dataEntrega":"%s","capacidadeMaxima":20,"responsavelId":%s}
                                """.formatted(produtoId, LocalDate.now().plusDays(5), funcionarioId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeItens").value(1))
                .andExpect(jsonPath("$.valorTotal").value(50.00))
                .andExpect(jsonPath("$.dataEntregaPrevista").value(LocalDate.now().plusDays(5).toString()));

        mvc.perform(post("/encomendas/" + encomendaId + "/confirmar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":" + funcionarioId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.pontosReservados").value(4));

        mvc.perform(patch("/encomendas/" + encomendaId + "/percentual-sinal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"percentual\":25,\"responsavelId\":" + administradorId + "}"))
                .andExpect(status().isOk());

        mvc.perform(post("/encomendas/" + encomendaId + "/equipe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"operadorId\":" + operadorId + ",\"responsavelId\":" + administradorId + "}"))
                .andExpect(status().isOk());

        mvc.perform(post("/encomendas/" + encomendaId + "/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\":12.50,\"forma\":\"PIX\",\"recebidoPorId\":" + funcionarioId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoPendente").value(37.50));

        mvc.perform(post("/encomendas/" + encomendaId + "/iniciar-producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":" + operadorId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_PRODUCAO"));

        mvc.perform(patch("/encomendas/" + encomendaId + "/especificacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"especificacao\":\"Arte floral verde\",\"responsavelId\":" + administradorId + "}"))
                .andExpect(status().isOk());

        mvc.perform(post("/encomendas/" + encomendaId + "/pronta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":" + operadorId + "}"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/encomendas/" + encomendaId + "/confirmar-revisao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":" + operadorId + "}"))
                .andExpect(status().isOk());

        mvc.perform(post("/encomendas/" + encomendaId + "/anexos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeArquivo\":\"arte.svg\",\"url\":\"https://example.com/arte.svg\",\"responsavelId\":"
                                + funcionarioId + "}"))
                .andExpect(status().isOk());

        mvc.perform(post("/encomendas/" + encomendaId + "/pronta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":" + operadorId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PRONTO"));

        mvc.perform(post("/encomendas/" + encomendaId + "/entrega")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":" + funcionarioId + "}"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/encomendas/" + encomendaId + "/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\":37.50,\"forma\":\"PIX\",\"recebidoPorId\":" + funcionarioId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoPendente").value(0.00));

        mvc.perform(post("/encomendas/" + encomendaId + "/entrega")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":" + funcionarioId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"));
    }
}
