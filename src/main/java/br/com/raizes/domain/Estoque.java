package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="estoques",uniqueConstraints=@UniqueConstraint(columnNames={"unidade_id","produto_id"})) @Getter @Setter @NoArgsConstructor
public class Estoque {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="unidade_id",nullable=false) private Unidade unidade;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="produto_id",nullable=false) private Produto produto;
 @Column(nullable=false) private int quantidade;
 @Version @Column(nullable=false) private long versao;
}
