package br.com.senac.buscamor.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.senac.buscamor.config.JwtService;
import br.com.senac.buscamor.dto.request.CadastroUsuarioDTO;
import br.com.senac.buscamor.dto.request.LoginDTO;
import br.com.senac.buscamor.dto.response.LoginResponseDTO;
import br.com.senac.buscamor.dto.response.UsuarioPerfil;
import br.com.senac.buscamor.mapper.UsuarioMapper;
import br.com.senac.buscamor.model.Reserva;
import br.com.senac.buscamor.model.UserRole;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.repository.ReservaRepository;
import br.com.senac.buscamor.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        ReservaRepository reservaRepository,
        UsuarioMapper usuarioMapper,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioPerfil cadastrarCliente(CadastroUsuarioDTO dto) {
        return salvarUsuarioComRole(dto, UserRole.USER);
    }

    @Transactional
    public UsuarioPerfil cadastrarFuncionario(CadastroUsuarioDTO dto) {
        return salvarUsuarioComRole(dto, UserRole.FUNC);
    }

    private UsuarioPerfil salvarUsuarioComRole(CadastroUsuarioDTO dto, UserRole role) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe um usuário cadastrado com este e-mail.");
        }
        if (usuarioRepository.existsByCpf(dto.cpf())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe um usuário cadastrado com este CPF.");
        }

        String senhaHash = passwordEncoder.encode(dto.senha());
        Usuario novoUsuario = usuarioMapper.toEntity(dto, senhaHash, role);
        Usuario salvo = usuarioRepository.save(novoUsuario);

        return usuarioMapper.toPerfilDTO(salvo);
    }

    public LoginResponseDTO autenticar(LoginDTO dto) {
        try {
            var authToken = new UsernamePasswordAuthenticationToken(dto.email(), dto.senha());
            var authentication = authenticationManager.authenticate(authToken);

            Usuario usuario = (Usuario) authentication.getPrincipal();
            String jwt = jwtService.gerarToken(usuario);

            return new LoginResponseDTO(jwt, "Bearer", usuarioMapper.toPerfilDTO(usuario));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }
    }

    public List<UsuarioPerfil> listarPorRole(UserRole role) {
        return usuarioRepository.findByRole(role).stream()
            .map(usuarioMapper::toPerfilDTO)
            .toList();
    }

    @Transactional
    public UsuarioPerfil alterarStatus(Long id, boolean ativo) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        usuario.setAtivo(ativo);
        return usuarioMapper.toPerfilDTO(usuarioRepository.save(usuario));
    }

@Transactional
    public void removerFuncionario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Funcionário não encontrado."));

        if (usuario.getRole() != UserRole.FUNC) {
            throw new IllegalArgumentException("Apenas contas de funcionários podem ser removidas.");
        }

        List<Reserva> reservas = reservaRepository.findAll();
        for (Reserva reserva : reservas) {
            boolean alterado = false;
            if (reserva.getFuncionarioCheckIn() != null && reserva.getFuncionarioCheckIn().getId().equals(id)) {
                reserva.setFuncionarioCheckIn(null);
                alterado = true;
            }
            if (reserva.getFuncionarioCheckOut() != null && reserva.getFuncionarioCheckOut().getId().equals(id)) {
                reserva.setFuncionarioCheckOut(null);
                alterado = true;
            }
            if (alterado) {
                reservaRepository.save(reserva);
            }
        }

        usuarioRepository.delete(usuario);
    }
}