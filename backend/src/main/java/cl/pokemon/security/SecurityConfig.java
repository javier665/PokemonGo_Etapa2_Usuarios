package cl.pokemon.security;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration public class SecurityConfig {
 @Bean SecurityFilterChain chain(HttpSecurity h,JwtFilter f)throws Exception{
  return h.csrf(x->x.disable()).cors(x->{}).sessionManagement(x->x.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(x->x.requestMatchers("/auth/login","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll()
    .requestMatchers(HttpMethod.GET,"/v2/pokemons","/v2/pokemons/**").permitAll()
    .requestMatchers("/v1/**","/v2/**").hasRole("ADMIN").anyRequest().permitAll())
   .addFilterBefore(f,UsernamePasswordAuthenticationFilter.class).build();
 }
}
