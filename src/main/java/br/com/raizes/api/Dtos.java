package br.com.raizes.api;
import br.com.raizes.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
public final class Dtos {
 private Dtos() {}
 public record CadastroRequest(@NotBlank String nome,@NotBlank @Email String email,@NotBlank @Size(min=8) String senha) {}
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String senha) {}
 public record LoginResponse(String accessToken,String tokenType,String role) {}
 public record UsuarioResponse(Long id,String nome,String email,Role role,boolean consentimentoFidelidade,int pontosSaldo) {}
 public record ConsentimentoRequest(@NotNull Boolean consentimento) {}
 public record UnidadeRequest(@NotBlank String nome,@NotBlank String cidade,@NotBlank @Size(min=2,max=2) String uf) {}
 public record UnidadeResponse(Long id,String nome,String cidade,String uf,boolean ativa) {}
 public record ProdutoRequest(@NotBlank String nome,@NotBlank String descricao) {}
 public record ProdutoResponse(Long id,String nome,String descricao,boolean ativo) {}
 public record CardapioRequest(@NotNull Long unidadeId,@NotNull Long produtoId,@NotNull @DecimalMin("0.01") BigDecimal preco,Boolean disponivel) {}
 public record CardapioResponse(Long id,Long unidadeId,Long produtoId,String produto,BigDecimal preco,boolean disponivel) {}
 public record MovimentoEstoqueRequest(@NotNull Long unidadeId,@NotNull Long produtoId,@NotNull @Positive Integer quantidade) {}
 public record EstoqueResponse(Long unidadeId,Long produtoId,int quantidade) {}
 public record ItemInput(@NotNull Long produtoId,@NotNull @Positive Integer quantidade) {}
 public record PedidoRequest(@NotNull Long unidadeId,@NotNull CanalPedido canalPedido,
   @NotEmpty List<@Valid ItemInput> itens,@NotNull @Pattern(regexp="MOCK") String formaPagamento,
   @Min(0) Integer pontosResgatar) {}
 public record ItemResponse(Long produtoId,String produto,int quantidade,BigDecimal precoUnitario,BigDecimal subtotal) {}
 public record PedidoResponse(Long id,Long unidadeId,Long clienteId,CanalPedido canalPedido,StatusPedido status,
   BigDecimal total,int pontosResgatados,Instant criadoEm,List<ItemResponse> itens) {}
 public record PagamentoRequest(@NotNull Boolean aprovar) {}
 public record PagamentoResponse(Long id,Long pedidoId,StatusPagamento status,String transacaoExterna,String mensagem,StatusPedido statusPedido) {}
 public record StatusRequest(@NotNull StatusPedido status) {}
 public record PontosResponse(Long clienteId,int saldo,boolean consentimentoFidelidade) {}
 public record AuditoriaResponse(Long id,Long usuarioId,String acao,String recurso,Long recursoId,String detalhes,Instant criadoEm) {}
}
