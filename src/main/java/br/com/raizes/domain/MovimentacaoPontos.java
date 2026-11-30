package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="movimentacoes_pontos") @Getter @Setter @NoArgsConstructor
public class MovimentacaoPontos {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="cliente_id",nullable=false) private Usuario cliente;
 @Column(name="pedido_id") private Long pedidoId;
 @Column(nullable=false) private int delta;
 @Column(nullable=false,length=50) private String motivo;
 @Column(name="criado_em",nullable=false,updatable=false) private Instant criadoEm = Instant.now();
}
