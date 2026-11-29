package br.com.roadmap.config;

import br.com.roadmap.domain.Enums.Papel;
import br.com.roadmap.domain.Usuario;
import br.com.roadmap.repository.Repositorios.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria o administrador inicial se (e somente se) ADMIN_SENHA estiver definida. */
@Component
public class AdminInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String email;
    private final String senha;

    public AdminInicial(UsuarioRepository usuarios, PasswordEncoder encoder,
                        @Value("${app.admin.email:admin@roadmap.dev}") String email,
                        @Value("${app.admin.senha:}") String senha) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (senha.isBlank() || usuarios.existsByEmail(email)) return;
        usuarios.save(new Usuario("Administrador", email, encoder.encode(senha), Papel.ADMIN));
        log.info("Administrador inicial criado: {}", email);
    }
}
