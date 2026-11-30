package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/pagamentos") @RequiredArgsConstructor
public class PagamentoController {
 private final PagamentoService pagamentos;
 @PostMapping("/mock/{pedidoId}") @PreAuthorize("hasAnyRole('CLIENTE','ATENDENTE','ADMIN')")
 public ResponseEntity<PagamentoResponse> mock(@PathVariable Long pedidoId,@Valid @RequestBody PagamentoRequest r){return ResponseEntity.status(201).body(pagamentos.simular(pedidoId,r));}
 @GetMapping("/pedidos/{pedidoId}") public PagamentoResponse consultar(@PathVariable Long pedidoId){return pagamentos.consultar(pedidoId);}
}
