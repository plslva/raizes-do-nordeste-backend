package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="pagamentos") @Getter @Setter @NoArgsConstructor
public class Pagamento {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="pedido_id",nullable=false,unique=true) private Pedido pedido;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private StatusPagamento status;
 @Column(name="transacao_externa",nullable=false,length=80) private String transacaoExterna;
 @Column(name="mensagem",nullable=false,length=180) private String mensagem;
 @Column(name="criado_em",nullable=false,updatable=false) private Instant criadoEm = Instant.now();
}
