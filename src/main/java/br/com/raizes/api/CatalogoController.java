package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequiredArgsConstructor
public class CatalogoController {
 private final CatalogoService catalogo;
 @GetMapping("/unidades") public Page<UnidadeResponse> unidades(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int limit){return catalogo.unidades(paginar(page,limit));}
 @PostMapping("/unidades") @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<UnidadeResponse> unidade(@Valid @RequestBody UnidadeRequest r){return ResponseEntity.status(201).body(catalogo.criarUnidade(r));}
 @GetMapping("/produtos") public Page<ProdutoResponse> produtos(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int limit){return catalogo.produtos(paginar(page,limit));}
 @PostMapping("/produtos") @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
 public ResponseEntity<ProdutoResponse> produto(@Valid @RequestBody ProdutoRequest r){return ResponseEntity.status(201).body(catalogo.criarProduto(r));}
 @GetMapping("/cardapios/unidades/{id}") public Page<CardapioResponse> menu(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int limit){return catalogo.cardapio(id,paginar(page,limit));}
 @PostMapping("/cardapios") @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
 public ResponseEntity<CardapioResponse> cardapio(@Valid @RequestBody CardapioRequest r){return ResponseEntity.status(201).body(catalogo.vincular(r));}
 private Pageable paginar(int page,int limit){if(page<0||limit<1||limit>50)throw ApiException.bad("page >= 0 e 1 <= limit <= 50");return PageRequest.of(page,limit,Sort.by("id").ascending());}
}
