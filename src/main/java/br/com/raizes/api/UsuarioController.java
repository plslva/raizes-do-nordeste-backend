package br.com.raizes.api;
import br.com.raizes.api.Dtos.*;
import br.com.raizes.application.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/usuarios") @RequiredArgsConstructor
public class UsuarioController {
 private final AuthService auth;
 @GetMapping("/me") public UsuarioResponse perfil(){return auth.dto(auth.atual());}
 @PatchMapping("/me/consentimento") public UsuarioResponse consentimento(@Valid @RequestBody ConsentimentoRequest r){return auth.consentir(r);}
}
