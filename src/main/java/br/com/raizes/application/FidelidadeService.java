package br.com.raizes.application;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @RequiredArgsConstructor
public class FidelidadeService {
 private final AuthService auth;
 private final MovimentacaoPontosRepository pontos;
 @Transactional(readOnly=true) public PontosResponse saldo(){var u=auth.atual();return new PontosResponse(u.getId(),u.getPontosSaldo(),u.isConsentimentoFidelidade());}
 @Transactional(readOnly=true) public List<?> historico(){var u=auth.atual();return pontos.findByClienteIdOrderByCriadoEmDesc(u.getId()).stream()
  .map(m->new RegistroPontos(m.getId(),m.getPedidoId(),m.getDelta(),m.getMotivo(),m.getCriadoEm())).toList();}
 public record RegistroPontos(Long id,Long pedidoId,int delta,String motivo,java.time.Instant criadoEm){}
}
