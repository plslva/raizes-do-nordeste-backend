package br.com.raizes.api;
import br.com.raizes.application.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingRequestHeaderException;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(ApiException.class)
 public ResponseEntity<ApiError> business(ApiException e,HttpServletRequest r) {
  return ResponseEntity.status(e.getStatus()).body(ApiError.of(e.getCode(),e.getMessage(),r.getRequestURI()));
 }
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<ApiError> beanValidation(MethodArgumentNotValidException e,HttpServletRequest r) {
  var details=e.getBindingResult().getFieldErrors().stream().map(f->new ApiError.Detail(f.getField(),Objects.toString(f.getDefaultMessage(),"valor inválido"))).toList();
  return ResponseEntity.badRequest().body(new ApiError("VALIDACAO","Dados inválidos",details,Instant.now(),r.getRequestURI(),UUID.randomUUID().toString()));
 }
 @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,MissingRequestHeaderException.class,ConstraintViolationException.class})
 public ResponseEntity<ApiError> invalid(Exception e,HttpServletRequest r) {
  return ResponseEntity.badRequest().body(ApiError.of("VALIDACAO","JSON, campo ou parâmetro inválido/ausente",r.getRequestURI()));
 }
 @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
 public ResponseEntity<ApiError> dbConflict(Exception e,HttpServletRequest r) {
  return ResponseEntity.status(409).body(ApiError.of("CONFLITO","Operação viola restrição de integridade",r.getRequestURI()));
 }
}
