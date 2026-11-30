package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="pedidos") @Getter @Setter @NoArgsConstructor
public class Pedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="cliente_id",nullable=false) private Usuario cliente;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="unidade_id",nullable=false) private Unidade unidade;
 @Enumerated(EnumType.STRING) @Column(name="canal_pedido",nullable=false,length=20) private CanalPedido canalPedido;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private StatusPedido status = StatusPedido.AGUARDANDO_PAGAMENTO;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total;
 @Column(name="pontos_resgatados",nullable=false) private int pontosResgatados;
 @Column(name="pontos_creditados",nullable=false) private boolean pontosCreditados;
 @Column(name="idempotency_key",nullable=false,unique=true,length=100) private String idempotencyKey;
 @Column(name="fingerprint",nullable=false,length=64) private String fingerprint;
 @Column(name="criado_em",nullable=false,updatable=false) private Instant criadoEm = Instant.now();
 @OneToMany(mappedBy="pedido",cascade=CascadeType.ALL,orphanRemoval=true) private List<ItemPedido> itens = new ArrayList<>();
 public void adicionar(ItemPedido item) { item.setPedido(this); itens.add(item); }
}
