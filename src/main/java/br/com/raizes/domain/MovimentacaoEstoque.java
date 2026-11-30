package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="movimentacoes_estoque") @Getter @Setter @NoArgsConstructor
public class MovimentacaoEstoque {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="estoque_id",nullable=false) private Estoque estoque;
 @Column(nullable=false,length=20) private String tipo;
 @Column(nullable=false) private int quantidade;
 @Column(name="pedido_id") private Long pedidoId;
 @Column(name="criado_em",nullable=false,updatable=false) private Instant criadoEm = Instant.now();
}
