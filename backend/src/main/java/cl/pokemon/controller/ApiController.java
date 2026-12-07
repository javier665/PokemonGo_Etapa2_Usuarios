package cl.pokemon.controller;
import cl.pokemon.dto.*;import cl.pokemon.model.Pokemon;import cl.pokemon.service.PokemonService;import cl.pokemon.security.JwtService;import jakarta.validation.Valid;import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @CrossOrigin(origins="*") public class ApiController {
 private final PokemonService p;private final JwtService jwt;@Value("${app.admin.username}") String admin;@Value("${app.admin.password}") String pass;
 public ApiController(PokemonService p,JwtService jwt){this.p=p;this.jwt=jwt;}
 @PostMapping("/auth/login") public Map<String,String> login(@Valid @RequestBody LoginRequest x){if(!admin.equals(x.getUsername())||!pass.equals(x.getPassword()))throw new RuntimeException("Credenciales incorrectas");return Map.of("token",jwt.issue(admin),"username",admin,"role","ADMIN");}
 @GetMapping("/v1/pokemons") public List<Pokemon> v1(){return p.all();}@PostMapping("/v1/pokemons") public ResponseEntity<Pokemon> create(@Valid @RequestBody PokemonRequest x){return ResponseEntity.status(201).body(p.create(x));}
 @GetMapping("/v2/pokemons") public List<Pokemon> v2(){return p.all();}@GetMapping("/v2/pokemons/{id}") public Pokemon detail(@PathVariable Long id){return p.get(id);}
 @PutMapping("/v2/pokemons/{id}") public Pokemon update(@PathVariable Long id,@Valid @RequestBody PokemonRequest x){return p.update(id,x);}
 @DeleteMapping("/v2/pokemons/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){p.delete(id);return ResponseEntity.noContent().build();}
 @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<?> missing(Exception e){return ResponseEntity.status(404).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(RuntimeException.class) public ResponseEntity<?> bad(Exception e){return ResponseEntity.status(401).body(Map.of("error",e.getMessage()));}
}