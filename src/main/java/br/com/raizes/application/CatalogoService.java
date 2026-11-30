package br.com.raizes.application;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.domain.*;
import br.com.raizes.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @RequiredArgsConstructor
public class CatalogoService {
 private final UnidadeRepository unidades;
 private final ProdutoRepository produtos;
 private final CardapioRepository cardapios;
 @Transactional public UnidadeResponse criarUnidade(UnidadeRequest r) {
  Unidade u=new Unidade();u.setNome(r.nome());u.setCidade(r.cidade());u.setUf(r.uf().toUpperCase());return map(unidades.save(u));
 }
 @Transactional(readOnly=true) public Page<UnidadeResponse> unidades(Pageable p){return unidades.findAll(p).map(this::map);}
 @Transactional public ProdutoResponse criarProduto(ProdutoRequest r) {
  Produto p=new Produto();p.setNome(r.nome());p.setDescricao(r.descricao());return map(produtos.save(p));
 }
 @Transactional(readOnly=true) public Page<ProdutoResponse> produtos(Pageable page){return produtos.findAll(page).map(this::map);}
 @Transactional public CardapioResponse vincular(CardapioRequest r) {
  if(cardapios.findByUnidadeIdAndProdutoId(r.unidadeId(),r.produtoId()).isPresent()) throw ApiException.conflict("Produto já vinculado à unidade");
  Unidade u=unidades.findById(r.unidadeId()).orElseThrow(()->ApiException.notFound("Unidade não encontrada"));
  Produto p=produtos.findById(r.produtoId()).orElseThrow(()->ApiException.notFound("Produto não encontrado"));
  CardapioUnidade c=new CardapioUnidade();c.setUnidade(u);c.setProduto(p);c.setPreco(r.preco());c.setDisponivel(r.disponivel()==null||r.disponivel());return map(cardapios.save(c));
 }
 @Transactional(readOnly=true) public Page<CardapioResponse> cardapio(Long unidadeId,Pageable p) {
  if(!unidades.existsById(unidadeId)) throw ApiException.notFound("Unidade não encontrada");
  return cardapios.findByUnidadeId(unidadeId,p).map(this::map);
 }
 public UnidadeResponse map(Unidade x){return new UnidadeResponse(x.getId(),x.getNome(),x.getCidade(),x.getUf(),x.isAtiva());}
 public ProdutoResponse map(Produto x){return new ProdutoResponse(x.getId(),x.getNome(),x.getDescricao(),x.isAtivo());}
 public CardapioResponse map(CardapioUnidade x){return new CardapioResponse(x.getId(),x.getUnidade().getId(),x.getProduto().getId(),x.getProduto().getNome(),x.getPreco(),x.vigente());}
}
