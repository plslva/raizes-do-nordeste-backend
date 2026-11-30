package br.com.raizes.infrastructure.payment;
import br.com.raizes.application.GatewayPagamento;
import br.com.raizes.domain.StatusPagamento;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;
/** Implementação exclusivamente didática. Nunca conecta a processadores de pagamento. */
@Component
public class GatewayPagamentoMock implements GatewayPagamento {
 @Override public Resultado cobrarMock(Long pedidoId,BigDecimal valor,boolean aprovar) {
  if(valor==null || valor.signum()<0) throw new IllegalArgumentException("Valor inválido");
  return new Resultado(aprovar?StatusPagamento.APROVADO:StatusPagamento.RECUSADO,
   "MOCK-"+UUID.randomUUID(),aprovar?"Pagamento simulado aprovado":"Pagamento simulado recusado");
 }
}
