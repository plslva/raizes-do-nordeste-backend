package br.com.raizes.application;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.config.JwtService;
import br.com.raizes.domain.*;
import br.com.raizes.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
@Service @RequiredArgsConstructor
public class AuthService {
 private final UsuarioRepository usuarios;
 private final PasswordEncoder encoder;
 private final JwtService jwt;
 private final AuditoriaService auditoria;
 @Transactional public UsuarioResponse cadastrar(CadastroRequest req) {
  if(usuarios.findByEmailIgnoreCase(req.email().trim()).isPresent()) throw ApiException.conflict("E-mail já cadastrado");
  Usuario u=new Usuario();u.setNome(req.nome().trim());u.setEmail(req.email().trim().toLowerCase());u.setSenhaHash(encoder.encode(req.senha()));
  u.setRole(Role.CLIENTE);u=usuarios.save(u);
  auditoria.registrar(u.getId(),"CADASTRAR_USUARIO","USUARIO",u.getId(),"Conta criada");
  return dto(u);
 }
 @Transactional(readOnly=true) public LoginResponse login(LoginRequest req) {
  Usuario u=usuarios.findByEmailIgnoreCase(req.email()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"CREDENCIAIS_INVALIDAS","Credenciais inválidas"));
  if(!encoder.matches(req.senha(),u.getSenhaHash())) throw new ApiException(HttpStatus.UNAUTHORIZED,"CREDENCIAIS_INVALIDAS","Credenciais inválidas");
  return new LoginResponse(jwt.generate(u),"Bearer",u.getRole().name());
 }
 public Usuario atual() {
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth==null || !auth.isAuthenticated()) throw new ApiException(HttpStatus.UNAUTHORIZED,"NAO_AUTENTICADO","Autentique-se");
  return usuarios.findByEmailIgnoreCase(auth.getName()).orElseThrow(()->ApiException.notFound("Usuário inválido"));
 }
 @Transactional public UsuarioResponse consentir(ConsentimentoRequest req) {
  Usuario u=usuarios.bloquear(atual().getId()).orElseThrow(()->ApiException.notFound("Cliente não encontrado"));
  u.setConsentimentoFidelidade(req.consentimento());u.setConsentimentoEm(req.consentimento()?Instant.now():null);
  auditoria.registrar(u.getId(),"ALTERAR_CONSENTIMENTO","USUARIO",u.getId(),"Consentimento="+req.consentimento());
  return dto(u);
 }
 public UsuarioResponse dto(Usuario u) {return new UsuarioResponse(u.getId(),u.getNome(),u.getEmail(),u.getRole(),u.isConsentimentoFidelidade(),u.getPontosSaldo());}
}
