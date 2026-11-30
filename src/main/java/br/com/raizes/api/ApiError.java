package br.com.raizes.api;
import java.time.Instant;
import java.util.List;
public record ApiError(String error,String message,List<Detail> details,Instant timestamp,String path,String requestId) {
 public record Detail(String field,String issue) {}
 public static ApiError of(String code,String message,String path) {
   return new ApiError(code,message,List.of(),Instant.now(),path,java.util.UUID.randomUUID().toString());
 }
}
