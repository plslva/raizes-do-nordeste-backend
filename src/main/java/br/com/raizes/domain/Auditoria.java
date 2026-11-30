package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="auditorias") @Getter @Setter @NoArgsConstructor
public class Auditoria {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="usuario_id") private Long usuarioId;
 @Column(nullable=false,length=80) private String acao;
 @Column(name="recurso",nullable=false,length=80) private String recurso;
 @Column(name="recurso_id") private Long recursoId;
 @Column(name="detalhes",length=400) private String detalhes;
 @Column(name="criado_em",nullable=false,updatable=false) private Instant criadoEm = Instant.now();
}
