package cl.pokemon;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import org.springframework.http.*;import org.springframework.security.crypto.password.PasswordEncoder;import java.util.List;
@RestController @RequestMapping("/interno/usuarios") public class UsuarioController {
private final UsuarioRepository repo;private final PasswordEncoder encoder;public UsuarioController(UsuarioRepository repo,PasswordEncoder encoder){this.repo=repo;this.encoder=encoder;}
public record Datos(@NotBlank @Size(max=50) String username,@NotBlank @Size(max=100) String nombre,@NotBlank @Pattern(regexp="ADMIN|ENTRENADOR") String rol,@Size(max=64) String password){}
@GetMapping public List<Usuario> list(){return repo.findAll();}
@GetMapping("/{id}") public Usuario get(@PathVariable Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public Usuario create(@Valid @RequestBody Datos d){return save(new Usuario(),d);}
@PutMapping("/{id}") public Usuario update(@PathVariable Long id,@Valid @RequestBody Datos d){return save(get(id),d);}
@DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){repo.delete(get(id));}
private Usuario save(Usuario u,Datos d){String name=d.username().trim().toLowerCase(java.util.Locale.ROOT);if(name.equals("admin")||(u.id==null?repo.existsByUsername(name):repo.existsByUsernameAndIdNot(name,u.id)))throw new ResponseStatusException(HttpStatus.CONFLICT,"Usuario reservado o duplicado");if(u.id==null||d.password()!=null&&!d.password().isBlank()){if(d.password()==null||d.password().length()<8||d.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Contraseña de 8 caracteres mínimo y 72 bytes máximo");u.passwordHash=encoder.encode(d.password());}u.username=name;u.nombre=d.nombre().trim();u.rol=d.rol();return repo.save(u);}
}