package br.com.raizes.application;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.domain.*;
import br.com.raizes.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
@Service @RequiredArgsConstructor
public class PedidoService {
 private final PedidoRepository pedidos;
 private final UsuarioRepository usuarios;
 private final UnidadeRepository unidades;
 private final ProdutoRepository produtos;
 private final CardapioRepository cardapios;
 private final EstoqueService estoque;
 private final AuditoriaService auditoria;
 private final MovimentacaoPontosRepository historicoPontos;
 private final AuthService auth;
 @Transactional public PedidoResponse criar(PedidoRequest r,String key) {
  if(key==null || key.isBlank() || key.length()>100) throw ApiException.bad("Envie Idempotency-Key com 1 a 100 caracteres");
  Usuario atual=auth.atual();
  String fingerprint=hash(atual.getId()+":"+r.toString());
  Optional<Pedido> existente=pedidos.findByIdempotencyKey(key);
  if(existente.isPresent()) {
   Pedido p=existente.get();
   if(!p.getCliente().getId().equals(atual.getId()) || !p.getFingerprint().equals(fingerprint)) throw ApiException.conflict("Idempotency-Key reutilizada com payload diferente");
   return map(p);
  }
  Unidade unidade=unidades.findById(r.unidadeId()).orElseThrow(()->ApiException.notFound("Unidade inexistente"));
  if(!unidade.isAtiva()) throw ApiException.conflict("Unidade desativada");
  TreeMap<Long,Integer> quantidades=new TreeMap<>();
  for(ItemInput item:r.itens()) {
   if(item.produtoId()==null || item.quantidade()==null || item.quantidade()<=0) throw ApiException.bad("Item inválido");
   try { quantidades.merge(item.produtoId(),item.quantidade(),Math::addExact); }
   catch(ArithmeticException e) { throw ApiException.bad("Quantidade total acima do permitido"); }
  }
  if(quantidades.isEmpty()) throw ApiException.bad("Informe itens");
  Pedido p=new Pedido();p.setCliente(atual);p.setUnidade(unidade);p.setCanalPedido(r.canalPedido());
  p.setIdempotencyKey(key);p.setFingerprint(fingerprint);
  BigDecimal soma=BigDecimal.ZERO;
  for(var entry:quantidades.entrySet()) {
   Produto produto=produtos.findById(entry.getKey()).orElseThrow(()->ApiException.notFound("Produto não encontrado: "+entry.getKey()));
   CardapioUnidade menu=cardapios.findByUnidadeIdAndProdutoId(unidade.getId(),produto.getId())
     .orElseThrow(()->ApiException.conflict("Produto indisponível nessa unidade"));
   if(!produto.isAtivo()||!menu.vigente()) throw ApiException.conflict("Produto não está à venda nesta unidade");
   ItemPedido item=new ItemPedido();item.setProduto(produto);item.setQuantidade(entry.getValue());item.setPrecoUnitario(menu.getPreco());
   item.setSubtotal(menu.getPreco().multiply(BigDecimal.valueOf(entry.getValue())));
   p.adicionar(item);soma=soma.add(item.getSubtotal());
  }
  int pontos=r.pontosResgatar()==null?0:r.pontosResgatar();
  if(pontos<0 || pontos%100!=0) throw ApiException.bad("Resgate permitido em múltiplos de 100 pontos");
  if(pontos>0) {
   Usuario bloqueado=usuarios.bloquear(atual.getId()).orElseThrow(()->ApiException.notFound("Usuário não encontrado"));
   if(!bloqueado.isConsentimentoFidelidade()) throw ApiException.conflict("Fidelidade depende de consentimento");
   if(bloqueado.getPontosSaldo()<pontos) throw ApiException.conflict("Saldo de pontos insuficiente");
   atual=bloqueado;p.setCliente(atual);
  }
  BigDecimal desconto=BigDecimal.valueOf(pontos).divide(BigDecimal.valueOf(100)).multiply(new BigDecimal("5.00"));
  if(desconto.compareTo(soma)>0) throw ApiException.bad("Resgate maior que o valor do pedido");
  p.setTotal(soma.subtract(desconto));p.setPontosResgatados(pontos);
  // saveAndFlush obtém ID antes de relacionar reservas e auditoria ao pedido.
  pedidos.saveAndFlush(p);
  for(ItemPedido i:p.getItens()) estoque.reservar(unidade.getId(),i.getProduto().getId(),i.getQuantidade(),p.getId());
  if(pontos>0) { atual.setPontosSaldo(atual.getPontosSaldo()-pontos);movimentarPontos(atual,p.getId(),-pontos,"RESGATE"); }
  auditoria.registrar(atual.getId(),"CRIAR_PEDIDO","PEDIDO",p.getId(),"Canal="+r.canalPedido());
  return map(p);
 }
 @Transactional(readOnly=true) public PedidoResponse detalhar(Long id) {
  Pedido p=pedidos.detalhar(id).orElseThrow(()->ApiException.notFound("Pedido não encontrado"));
  verificarAcesso(p);return map(p);
 }
 @Transactional(readOnly=true) public Page<PedidoResponse> listar(CanalPedido canal,StatusPedido status,Pageable pageable) {
  Usuario u=auth.atual();
  boolean podeVerTodos=u.getRole()!=Role.CLIENTE;
  Specification<Pedido> filtros=(root,query,cb)->{
   List<jakarta.persistence.criteria.Predicate> condicoes=new ArrayList<>();
   if(canal!=null) condicoes.add(cb.equal(root.get("canalPedido"),canal));
   if(status!=null) condicoes.add(cb.equal(root.get("status"),status));
   if(!podeVerTodos) condicoes.add(cb.equal(root.get("cliente").get("id"),u.getId()));
   return cb.and(condicoes.toArray(new jakarta.persistence.criteria.Predicate[0]));
  };
  return pedidos.findAll(filtros,pageable).map(this::map);
 }
 @Transactional public PedidoResponse mudarStatus(Long id,StatusPedido proximo) {
  Pedido p=pedidos.findById(id).orElseThrow(()->ApiException.notFound("Pedido não encontrado"));
  boolean valido=switch(p.getStatus()){
   case PAGO -> proximo==StatusPedido.EM_PREPARO;
   case EM_PREPARO -> proximo==StatusPedido.PRONTO;
   case PRONTO -> proximo==StatusPedido.ENTREGUE;
   default -> false;
  };
  if(!valido) throw ApiException.conflict("Transição de status não permitida: "+p.getStatus()+" -> "+proximo);
  p.setStatus(proximo);
  if(proximo==StatusPedido.ENTREGUE && !p.isPontosCreditados() && p.getCliente().isConsentimentoFidelidade()) {
   Usuario cliente=usuarios.bloquear(p.getCliente().getId()).orElseThrow();
   int pontos=p.getTotal().setScale(0,RoundingMode.DOWN).intValue();
   if(pontos>0){cliente.setPontosSaldo(Math.addExact(cliente.getPontosSaldo(),pontos));movimentarPontos(cliente,p.getId(),pontos,"COMPRA_ENTREGUE");}
   p.setPontosCreditados(true);
  }
  auditoria.registrar(auth.atual().getId(),"ATUALIZAR_STATUS","PEDIDO",p.getId(),"Novo status="+proximo);
  return map(p);
 }
 @Transactional public PedidoResponse cancelar(Long id) {
  Pedido p=pedidos.findById(id).orElseThrow(()->ApiException.notFound("Pedido não encontrado"));
  verificarAcesso(p);
  if(p.getStatus()!=StatusPedido.AGUARDANDO_PAGAMENTO && p.getStatus()!=StatusPedido.PAGAMENTO_RECUSADO)
   throw ApiException.conflict("Pedido pago exige tratamento de estorno fora do mock; cancelamento bloqueado");
  if(p.getStatus()==StatusPedido.AGUARDANDO_PAGAMENTO) liberarEstoque(p);
  restaurarPontos(p);p.setStatus(StatusPedido.CANCELADO);
  auditoria.registrar(auth.atual().getId(),"CANCELAR_PEDIDO","PEDIDO",p.getId(),"Cancelamento pré-pagamento");
  return map(p);
 }
 @Transactional public void liberarEstoque(Pedido p){
  for(ItemPedido i:p.getItens()) estoque.devolver(p.getUnidade().getId(),i.getProduto().getId(),i.getQuantidade(),p.getId());
 }
 @Transactional public void restaurarPontos(Pedido p){
  if(p.getPontosResgatados()<=0)return;
  Usuario cliente=usuarios.bloquear(p.getCliente().getId()).orElseThrow();
  cliente.setPontosSaldo(cliente.getPontosSaldo()+p.getPontosResgatados());
  movimentarPontos(cliente,p.getId(),p.getPontosResgatados(),"ESTORNO_RESGATE");
  p.setPontosResgatados(0);
 }
 private void movimentarPontos(Usuario cliente,Long pedidoId,int delta,String motivo) {
  MovimentacaoPontos m=new MovimentacaoPontos();m.setCliente(cliente);m.setPedidoId(pedidoId);m.setDelta(delta);m.setMotivo(motivo);historicoPontos.save(m);
 }
 public void verificarAcesso(Pedido p) {
  Usuario u=auth.atual();
  if(u.getRole()==Role.CLIENTE && !p.getCliente().getId().equals(u.getId()))throw ApiException.forbidden();
 }
 public PedidoResponse map(Pedido p) {
  List<ItemResponse> itens=p.getItens().stream().map(i->new ItemResponse(i.getProduto().getId(),i.getProduto().getNome(),i.getQuantidade(),i.getPrecoUnitario(),i.getSubtotal())).toList();
  return new PedidoResponse(p.getId(),p.getUnidade().getId(),p.getCliente().getId(),p.getCanalPedido(),p.getStatus(),p.getTotal(),p.getPontosResgatados(),p.getCriadoEm(),itens);
 }
 private String hash(String input) {
  try {byte[] b=MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));return HexFormat.of().formatHex(b);}
  catch(Exception e){throw new IllegalStateException(e);}
 }
}
