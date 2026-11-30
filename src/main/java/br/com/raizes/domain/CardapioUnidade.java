package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="cardapios",uniqueConstraints=@UniqueConstraint(columnNames={"unidade_id","produto_id"})) @Getter @Setter @NoArgsConstructor
public class CardapioUnidade {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="unidade_id",nullable=false) private Unidade unidade;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="produto_id",nullable=false) private Produto produto;
 @Column(name="preco",nullable=false,precision=12,scale=2) private BigDecimal preco;
 @Column(nullable=false) private boolean disponivel = true;
 @Column(name="inicio_vigencia") private LocalDate inicioVigencia;
 @Column(name="fim_vigencia") private LocalDate fimVigencia;
 public boolean vigente() { var hoje=LocalDate.now(); return disponivel && (inicioVigencia==null || !hoje.isBefore(inicioVigencia)) && (fimVigencia==null || !hoje.isAfter(fimVigencia)); }
}
