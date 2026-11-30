package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/fidelidade") @RequiredArgsConstructor
public class FidelidadeController {
 private final FidelidadeService fidelidade;
 @GetMapping("/saldo") public PontosResponse saldo(){return fidelidade.saldo();}
 @GetMapping("/historico") public List<?> historico(){return fidelidade.historico();}
}
