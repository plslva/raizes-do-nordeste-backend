package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/auditoria") @RequiredArgsConstructor
public class AuditoriaController {
 private final AuditoriaService auditoria;
 @GetMapping @PreAuthorize("hasRole('ADMIN')") public List<AuditoriaResponse> listar(){return auditoria.listar();}
}
