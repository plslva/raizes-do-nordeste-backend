package br.com.raizes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="usuarios") @Getter @Setter @NoArgsConstructor
public class Usuario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nome;
 @Column(nullable=false,unique=true,length=180) private String email;
 @Column(name="senha_hash",nullable=false,length=100) private String senhaHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Role role = Role.CLIENTE;
 @Column(name="consentimento_fidelidade",nullable=false) private boolean consentimentoFidelidade;
 @Column(name="consentimento_em",columnDefinition="timestamp(6)") private Instant consentimentoEm;
 @Column(name="pontos_saldo",nullable=false) private int pontosSaldo;
 @Column(name="criado_em",nullable=false,updatable=false) private Instant criadoEm = Instant.now();
}
