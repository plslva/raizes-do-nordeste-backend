package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/estoque") @RequiredArgsConstructor @PreAuthorize("hasAnyRole('ADMIN','GERENTE','ATENDENTE')")
public class EstoqueController {
 private final EstoqueService estoque;
 @GetMapping public EstoqueResponse consultar(@RequestParam Long unidadeId,@RequestParam Long produtoId){return estoque.consultar(unidadeId,produtoId);}
 @PostMapping("/entradas") public ResponseEntity<EstoqueResponse> entrada(@Valid @RequestBody MovimentoEstoqueRequest r){return ResponseEntity.status(201).body(estoque.entrada(r));}
 @PostMapping("/saidas") public EstoqueResponse saida(@Valid @RequestBody MovimentoEstoqueRequest r){return estoque.saida(r);}
}
