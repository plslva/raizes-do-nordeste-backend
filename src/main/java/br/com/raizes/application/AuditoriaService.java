package br.com.raizes.application;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.domain.*;
import br.com.raizes.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @RequiredArgsConstructor
public class AuditoriaService {
 private final AuditoriaRepository auditorias;
 @Transactional public void registrar(Long uid,String acao,String recurso,Long recursoId,String detalhes) {
  Auditoria a=new Auditoria();a.setUsuarioId(uid);a.setAcao(acao);a.setRecurso(recurso);a.setRecursoId(recursoId);a.setDetalhes(detalhes);
  auditorias.save(a);
 }
 @Transactional(readOnly=true) public List<AuditoriaResponse> listar() {
  return auditorias.findTop50ByOrderByCriadoEmDesc().stream().map(a->new AuditoriaResponse(a.getId(),a.getUsuarioId(),a.getAcao(),a.getRecurso(),a.getRecursoId(),a.getDetalhes(),a.getCriadoEm())).toList();
 }
}
