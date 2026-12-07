package cl.pokemon;

import cl.pokemon.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;
import java.util.Locale;

@RestController
public class AuthController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @Value("${app.admin.username}")
    String admin;

    @Value("${app.admin.password}")
    String pass;

    public AuthController(
            UsuarioRepository repo,
            PasswordEncoder encoder,
            JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public record LoginRequest(
            String username,
            String password) {}

    @PostMapping("/auth/login")
    public Map<String, String> login(
            @RequestBody LoginRequest x) {

        if (x.username() == null || x.password() == null) {
            throw incorrectas();
        }

        String username = x.username()
                .trim().toLowerCase(Locale.ROOT);

        if (admin.equals(username)) {
            if (!pass.equals(x.password())) {
                throw incorrectas();
            }

            return Map.of(
                    "token", jwt.issue(admin, "ADMIN"),
                    "username", admin,
                    "role", "ADMIN"
            );
        }

        Usuario u = repo.findByUsername(username)
                .orElseThrow(this::incorrectas);

        if (!encoder.matches(x.password(), u.passwordHash)) {
            throw incorrectas();
        }

        return Map.of(
                "token", jwt.issue(u.username, u.rol),
                "username", u.username,
                "role", u.rol
        );
    }

    private ResponseStatusException incorrectas() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
        );
    }
}
