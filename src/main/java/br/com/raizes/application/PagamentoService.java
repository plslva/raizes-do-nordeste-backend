package br.com.raizes.application;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.domain.*;
import br.com.raizes.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class PagamentoService {
 private final PagamentoRepository pagamentos;
 private final PedidoRepository pedidos;
 private final PedidoService pedidoService;
 private final AuthService auth;
 private final AuditoriaService auditoria;
 private final GatewayPagamento gateway;
 @Transactional public PagamentoResponse simular(Long pedidoId,PagamentoRequest req) {
  Pedido p=pedidos.findById(pedidoId).orElseThrow(()->ApiException.notFound("Pedido não encontrado"));
  pedidoService.verificarAcesso(p);
  var anterior=pagamentos.findByPedidoId(pedidoId);
  if(anterior.isPresent()){
   Pagamento ja=anterior.get();
   if((ja.getStatus()==StatusPagamento.APROVADO)==req.aprovar()) return map(ja);
   throw ApiException.conflict("Pagamento já processado com outro resultado");
  }
  if(p.getStatus()!=StatusPedido.AGUARDANDO_PAGAMENTO)throw ApiException.conflict("Pedido indisponível para pagamento");
  var resultado=gateway.cobrarMock(pedidoId,p.getTotal(),req.aprovar());
  Pagamento pag=new Pagamento();pag.setPedido(p);pag.setStatus(resultado.status());
  pag.setTransacaoExterna(resultado.transacaoExterna());
  pag.setMensagem(resultado.mensagem());
  pagamentos.saveAndFlush(pag);
  if(req.aprovar())p.setStatus(StatusPedido.PAGO);
  else {pedidoService.liberarEstoque(p);pedidoService.restaurarPontos(p);p.setStatus(StatusPedido.PAGAMENTO_RECUSADO);}
  auditoria.registrar(auth.atual().getId(),"PAGAMENTO_MOCK","PEDIDO",p.getId(),"Status="+pag.getStatus());
  return map(pag);
 }
 @Transactional(readOnly=true) public PagamentoResponse consultar(Long pedidoId) {
  Pedido p=pedidos.findById(pedidoId).orElseThrow(()->ApiException.notFound("Pedido não encontrado"));
  pedidoService.verificarAcesso(p);
  Pagamento pag=pagamentos.findByPedidoId(pedidoId).orElseThrow(()->ApiException.notFound("Pagamento ainda não realizado"));
  return map(pag);
 }
 private PagamentoResponse map(Pagamento x){return new PagamentoResponse(x.getId(),x.getPedido().getId(),x.getStatus(),x.getTransacaoExterna(),x.getMensagem(),x.getPedido().getStatus());}
}
