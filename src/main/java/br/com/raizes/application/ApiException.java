package br.com.raizes.application;
import org.springframework.http.HttpStatus;
import lombok.Getter;
@Getter
public class ApiException extends RuntimeException {
 private final HttpStatus status;
 private final String code;
 public ApiException(HttpStatus status,String code,String message) { super(message);this.status=status;this.code=code; }
 public static ApiException notFound(String message) { return new ApiException(HttpStatus.NOT_FOUND,"NAO_ENCONTRADO",message); }
 public static ApiException conflict(String message) { return new ApiException(HttpStatus.CONFLICT,"CONFLITO",message); }
 public static ApiException bad(String message) { return new ApiException(HttpStatus.BAD_REQUEST,"VALIDACAO",message); }
 public static ApiException forbidden() { return new ApiException(HttpStatus.FORBIDDEN,"ACESSO_NEGADO","Sem autorização para este recurso"); }
}
