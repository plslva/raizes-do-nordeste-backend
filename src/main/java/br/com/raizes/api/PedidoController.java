package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import br.com.raizes.domain.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
@RestController @RequestMapping("/pedidos") @RequiredArgsConstructor
public class PedidoController {
 private final PedidoService pedidos;
 @Operation(summary="Criar pedido e reservar estoque de forma transacional (Idempotency-Key obrigatória)")
 @PostMapping @PreAuthorize("hasAnyRole('CLIENTE','ATENDENTE','ADMIN')")
 public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest r,@RequestHeader("Idempotency-Key") String key){return ResponseEntity.status(201).body(pedidos.criar(r,key));}
 @GetMapping public Page<PedidoResponse> listar(@RequestParam(required=false) CanalPedido canalPedido,@RequestParam(required=false) StatusPedido status,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int limit){
  if(page<0||limit<1||limit>50)throw ApiException.bad("Paginação inválida (page>=0,limit entre 1 e 50)");
  return pedidos.listar(canalPedido,status,PageRequest.of(page,limit,Sort.by("criadoEm").descending()));
 }
 @GetMapping("/{id}") public PedidoResponse detalhar(@PathVariable Long id){return pedidos.detalhar(id);}
 @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('COZINHA','GERENTE','ADMIN')")
 public PedidoResponse status(@PathVariable Long id,@Valid @RequestBody StatusRequest r){return pedidos.mudarStatus(id,r.status());}
 @PatchMapping("/{id}/cancelamento") public PedidoResponse cancelar(@PathVariable Long id){return pedidos.cancelar(id);}
}
