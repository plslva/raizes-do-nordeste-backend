package br.com.raizes;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
@DirtiesContext(classMode=DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class FluxoPedidoIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper json;
 private String token(String email) throws Exception {
  String body="{\"email\":\""+email+"\",\"senha\":\"senha-forte-testes\"}";
  String out=mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
   .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
  return json.readTree(out).get("accessToken").asText();
 }
 private JsonNode criarPedido(String token,String canal,int quantidade) throws Exception {
  String body="{\"unidadeId\":1,\"canalPedido\":\""+canal+"\",\"formaPagamento\":\"MOCK\",\"itens\":[{\"produtoId\":1,\"quantidade\":"+quantidade+"}]}";
  String response=mvc.perform(post("/pedidos").header("Authorization","Bearer "+token)
    .header("Idempotency-Key",UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON).content(body))
    .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  return json.readTree(response);
 }
 @Test void pedidoPagamentoAprovadoEEntrega() throws Exception {
  String cliente=token("cliente@raizes.local");String cozinha=token("cozinha@raizes.local");
  JsonNode p=criarPedido(cliente,"APP",2);long id=p.get("id").asLong();
  mvc.perform(post("/pagamentos/mock/"+id).header("Authorization","Bearer "+cliente)
   .contentType(MediaType.APPLICATION_JSON).content("{\"aprovar\":true}"))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.statusPedido").value("PAGO"));
  for(String etapa:new String[]{"EM_PREPARO","PRONTO","ENTREGUE"}) {
   mvc.perform(patch("/pedidos/"+id+"/status").header("Authorization","Bearer "+cozinha)
     .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\""+etapa+"\"}"))
     .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(etapa));
  }
 }
 @Test void estoqueInsuficienteEFaltaDeToken() throws Exception {
  String cliente=token("cliente@raizes.local");
  mvc.perform(get("/pedidos")).andExpect(status().isUnauthorized());
  String body="{\"unidadeId\":1,\"canalPedido\":\"TOTEM\",\"formaPagamento\":\"MOCK\",\"itens\":[{\"produtoId\":1,\"quantidade\":9999}]}";
  mvc.perform(post("/pedidos").header("Authorization","Bearer "+cliente)
   .header("Idempotency-Key",UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON).content(body))
   .andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("CONFLITO"));
 }
 @Test void pagamentoRecusadoDevolveEstoqueEPerfilClienteNaoAlteraStatus() throws Exception {
  String cliente=token("cliente@raizes.local");String admin=token("admin@raizes.local");
  JsonNode p=criarPedido(cliente,"WEB",3);long id=p.get("id").asLong();
  mvc.perform(patch("/pedidos/"+id+"/status").header("Authorization","Bearer "+cliente)
   .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"EM_PREPARO\"}"))
   .andExpect(status().isForbidden());
  mvc.perform(post("/pagamentos/mock/"+id).header("Authorization","Bearer "+cliente)
   .contentType(MediaType.APPLICATION_JSON).content("{\"aprovar\":false}"))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.statusPedido").value("PAGAMENTO_RECUSADO"));
  mvc.perform(get("/estoque").header("Authorization","Bearer "+admin)
   .param("unidadeId","1").param("produtoId","1"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.quantidade").value(100));
 }
}
