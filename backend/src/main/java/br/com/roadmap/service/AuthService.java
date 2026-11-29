package br.com.roadmap.service;

import br.com.roadmap.domain.Enums.Papel;
import br.com.roadmap.domain.Usuario;
import br.com.roadmap.exception.RegraDeNegocioException;
import br.com.roadmap.repository.Repositorios.UsuarioRepository;
import br.com.roadmap.security.JwtService;
import br.com.roadmap.web.dto.Dtos.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final ApplicationEventPublisher eventos;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt,
                       ApplicationEventPublisher eventos) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
        this.eventos = eventos;
    }

    @Transactional
    public TokenResponse registrar(RegistroRequest req) {
        String email = req.email().trim().toLowerCase();
        // RN01: e-mail unico
        if (usuarios.existsByEmail(email)) {
            throw new RegraDeNegocioException("RN01: ja existe um usuario com este e-mail.");
        }
        var usuario = usuarios.save(new Usuario(req.nome().trim(), email, encoder.encode(req.senha()), Papel.ALUNO));
        eventos.publishEvent(new EventoDominio.UsuarioRegistrado(usuario.getId(), usuario.getNome()));
        return token(usuario);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        var usuario = usuarios.findByEmail(req.email().trim().toLowerCase())
                .filter(u -> encoder.matches(req.senha(), u.getSenhaHash()))
                // mensagem generica de proposito: nao revela se o e-mail existe
                .orElseThrow(() -> new RegraDeNegocioException("Credenciais invalidas."));
        return token(usuario);
    }

    private TokenResponse token(Usuario u) {
        return new TokenResponse(jwt.gerar(u), "Bearer", jwt.expiracaoSegundos(), UsuarioResponse.de(u));
    }
}
