package br.com.senac.buscamor.controller;

//ROTAS LOGIN/CADASTRO

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.buscamor.dto.request.CadastroUsuarioDTO;
import br.com.senac.buscamor.dto.request.LoginDTO;
import br.com.senac.buscamor.dto.response.LoginResponseDTO;
import br.com.senac.buscamor.dto.response.UsuarioPerfil;
import br.com.senac.buscamor.mapper.UsuarioMapper;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    public AuthController(UsuarioService usuarioService, UsuarioMapper usuarioMapper) {
        this.usuarioService = usuarioService;
        this.usuarioMapper = usuarioMapper;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioPerfil> cadastrar(@RequestBody @Valid CadastroUsuarioDTO dto) {
        UsuarioPerfil criado = usuarioService.cadastrarCliente(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginDTO dto) {
        return ResponseEntity.ok(usuarioService.autenticar(dto));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioPerfil> meuPerfil(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(usuarioMapper.toPerfilDTO(usuario));
    }
}
