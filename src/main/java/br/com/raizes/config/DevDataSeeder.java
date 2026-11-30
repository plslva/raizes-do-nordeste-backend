package br.com.raizes.config;

import br.com.raizes.domain.CardapioUnidade;
import br.com.raizes.domain.Estoque;
import br.com.raizes.domain.Produto;
import br.com.raizes.domain.Role;
import br.com.raizes.domain.Unidade;
import br.com.raizes.domain.Usuario;
import br.com.raizes.infrastructure.repository.CardapioRepository;
import br.com.raizes.infrastructure.repository.EstoqueRepository;
import br.com.raizes.infrastructure.repository.ProdutoRepository;
import br.com.raizes.infrastructure.repository.UnidadeRepository;
import br.com.raizes.infrastructure.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
@Configuration @Profile({"dev","test"})
public class DevDataSeeder {
 @Bean ApplicationRunner devSeed(UsuarioRepository users,UnidadeRepository unidades,ProdutoRepository produtos,
    CardapioRepository cardapios,EstoqueRepository estoques,PasswordEncoder encoder,@Value("${app.seed.admin-password}") String pwd) {
  return args->{
   for(Role role:new Role[]{Role.ADMIN,Role.GERENTE,Role.COZINHA,Role.CLIENTE}) {
    String login=role.name().toLowerCase()+"@raizes.local";
    if(users.findByEmailIgnoreCase(login).isEmpty()) {
     Usuario u=new Usuario();u.setNome("Usuário de teste "+role);u.setEmail(login);u.setRole(role);
     u.setSenhaHash(encoder.encode(pwd));users.save(u);
    }
   }
   if(unidades.count()==0){Unidade u=new Unidade();u.setNome("Raízes Recife Centro");u.setCidade("Recife");u.setUf("PE");unidades.save(u);}
   if(produtos.count()==0){Produto p=new Produto();p.setNome("Cuscuz tradicional");p.setDescricao("Cuscuz de milho com manteiga");produtos.save(p);
    Produto p2=new Produto();p2.setNome("Tapioca queijo");p2.setDescricao("Tapioca com queijo coalho");produtos.save(p2);}
   if(cardapios.count()==0){
     Unidade u=unidades.findAll().get(0);
     for(Produto p:produtos.findAll()){
      CardapioUnidade c=new CardapioUnidade();c.setUnidade(u);c.setProduto(p);
      c.setPreco(new BigDecimal(p.getNome().startsWith("Cuscuz")?"12.50":"16.00"));cardapios.save(c);
     }
   }
   if(estoques.count()==0){
    Unidade u=unidades.findAll().get(0);
    for(Produto p:produtos.findAll()){Estoque e=new Estoque();e.setUnidade(u);e.setProduto(p);e.setQuantidade(100);estoques.save(e);}
   }
  };
 }
}
