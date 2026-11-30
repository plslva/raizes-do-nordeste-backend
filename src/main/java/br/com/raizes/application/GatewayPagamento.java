package br.com.raizes.application;
import br.com.raizes.domain.StatusPagamento;
import java.math.BigDecimal;
/** Contrato da integração: um gateway real pode substituir o simulador sem alterar o caso de uso. */
public interface GatewayPagamento {
 Resultado cobrarMock(Long pedidoId,BigDecimal valor,boolean aprovar);
 record Resultado(StatusPagamento status,String transacaoExterna,String mensagem) {}
}
