package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
@RestController @RequestMapping("/auth") @RequiredArgsConstructor
public class AuthController {
 private final AuthService auth;
 @Operation(summary="Criar conta de cliente (senha com BCrypt)")
 @PostMapping("/cadastro") public ResponseEntity<UsuarioResponse> cadastro(@Valid @RequestBody CadastroRequest r){return ResponseEntity.status(201).body(auth.cadastrar(r));}
 @Operation(summary="Autenticar e retornar token JWT")
 @PostMapping("/login") public LoginResponse login(@Valid @RequestBody LoginRequest r){return auth.login(r);}
}
