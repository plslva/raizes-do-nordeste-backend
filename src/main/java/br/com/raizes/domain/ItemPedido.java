package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="itens_pedido") @Getter @Setter @NoArgsConstructor
public class ItemPedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pedido_id",nullable=false) private Pedido pedido;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="produto_id",nullable=false) private Produto produto;
 @Column(nullable=false) private int quantidade;
 @Column(name="preco_unitario",nullable=false,precision=12,scale=2) private BigDecimal precoUnitario;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal subtotal;
}
