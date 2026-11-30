package br.com.raizes.config;
import br.com.raizes.api.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@EnableMethodSecurity @Configuration @RequiredArgsConstructor
public class SecurityConfig {
 private final JwtAuthFilter jwtFilter;
 private final ObjectMapper mapper;
 @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(12); }
 @Bean org.springframework.boot.web.servlet.FilterRegistrationBean<JwtAuthFilter> disableServletFilterRegistration(JwtAuthFilter filter) {
   var bean=new org.springframework.boot.web.servlet.FilterRegistrationBean<>(filter);
   bean.setEnabled(false); // JWT filter must run inside Spring Security only
   return bean;
 }
 @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
  return http.csrf(csrf->csrf.disable())
   .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a
     .requestMatchers("/auth/**","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/actuator/health").permitAll()
     .requestMatchers(org.springframework.http.HttpMethod.GET,"/unidades/**","/produtos/**","/cardapios/**").permitAll()
     .anyRequest().authenticated())
   .exceptionHandling(e->e
     .authenticationEntryPoint((req,res,ex)->writeError(res,401,"NAO_AUTENTICADO","Token ausente ou inválido",req.getRequestURI()))
     .accessDeniedHandler((req,res,ex)->writeError(res,403,"ACESSO_NEGADO","Perfil sem permissão",req.getRequestURI())))
   .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class)
   .build();
 }
 private void writeError(jakarta.servlet.http.HttpServletResponse res,int status,String code,String message,String path) throws java.io.IOException {
  res.setStatus(status); res.setContentType(MediaType.APPLICATION_JSON_VALUE);res.setCharacterEncoding("UTF-8");
  mapper.writeValue(res.getWriter(),ApiError.of(code,message,path));
 }
}
