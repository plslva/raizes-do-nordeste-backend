package br.com.raizes.application;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.domain.*;
import br.com.raizes.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class EstoqueService {
 private final EstoqueRepository estoques;
 private final UnidadeRepository unidades;
 private final ProdutoRepository produtos;
 private final MovimentacaoEstoqueRepository movimentacoes;
 private final AuditoriaService auditoria;
 private final AuthService auth;
 @Transactional public EstoqueResponse entrada(MovimentoEstoqueRequest r){return ajustar(r.unidadeId(),r.produtoId(),r.quantidade(),"ENTRADA",null);}
 @Transactional public EstoqueResponse saida(MovimentoEstoqueRequest r){return ajustar(r.unidadeId(),r.produtoId(),-r.quantidade(),"SAIDA",null);}
 @Transactional public EstoqueResponse ajustar(Long unidadeId,Long produtoId,int delta,String tipo,Long pedidoId){
  if(delta==0) throw ApiException.bad("Quantidade não pode ser zero");
  Unidade u=unidades.findById(unidadeId).orElseThrow(()->ApiException.notFound("Unidade não encontrada"));
  Produto p=produtos.findById(produtoId).orElseThrow(()->ApiException.notFound("Produto não encontrado"));
  Estoque e=estoques.bloquear(unidadeId,produtoId).orElseGet(()->{
   if(delta<0) throw ApiException.conflict("Estoque insuficiente");
   Estoque x=new Estoque();x.setUnidade(u);x.setProduto(p);x.setQuantidade(0);return estoques.saveAndFlush(x);
  });
  if((long)e.getQuantidade()+delta<0) throw ApiException.conflict("Estoque insuficiente");
  e.setQuantidade(e.getQuantidade()+delta);
  movimentar(e,tipo,Math.abs(delta),pedidoId);
  if(pedidoId==null) auditoria.registrar(auth.atual().getId(),"AJUSTAR_ESTOQUE","ESTOQUE",e.getId(),"Tipo="+tipo+"; quantidade="+Math.abs(delta));
  return new EstoqueResponse(unidadeId,produtoId,e.getQuantidade());
 }
 @Transactional public Estoque reservar(Long unidadeId,Long produtoId,int quantidade,Long pedidoId){
  Estoque e=estoques.bloquear(unidadeId,produtoId).orElseThrow(()->ApiException.conflict("Sem saldo do produto na unidade"));
  if(e.getQuantidade()<quantidade) throw ApiException.conflict("Estoque insuficiente para produto "+produtoId);
  e.setQuantidade(e.getQuantidade()-quantidade);
  movimentar(e,"RESERVA",quantidade,pedidoId);
  return e;
 }
 @Transactional public void devolver(Long unidadeId,Long produtoId,int quantidade,Long pedidoId) {
  Estoque e=estoques.bloquear(unidadeId,produtoId).orElseThrow(()->ApiException.notFound("Estoque não encontrado para devolução"));
  e.setQuantidade(e.getQuantidade()+quantidade);movimentar(e,"DEVOLUCAO",quantidade,pedidoId);
 }
 private void movimentar(Estoque e,String tipo,int quantidade,Long pedidoId) {
  MovimentacaoEstoque m=new MovimentacaoEstoque();m.setEstoque(e);m.setTipo(tipo);m.setQuantidade(quantidade);m.setPedidoId(pedidoId);movimentacoes.save(m);
 }
 @Transactional(readOnly=true) public EstoqueResponse consultar(Long unidadeId,Long produtoId) {
  if(!unidades.existsById(unidadeId))throw ApiException.notFound("Unidade não encontrada");
  if(!produtos.existsById(produtoId))throw ApiException.notFound("Produto não encontrado");
  int q=estoques.findByUnidadeIdAndProdutoId(unidadeId,produtoId).map(Estoque::getQuantidade).orElse(0);
  return new EstoqueResponse(unidadeId,produtoId,q);
 }
}
