package br.com.senac.buscamor.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.senac.buscamor.dto.request.AtualizarStatusQuartoDTO;
import br.com.senac.buscamor.dto.request.CadastrarQuartoDTO;
import br.com.senac.buscamor.dto.request.CadastroUsuarioDTO;
import br.com.senac.buscamor.dto.response.QuartoExibicaoDTO;
import br.com.senac.buscamor.dto.response.UsuarioPerfil;
import br.com.senac.buscamor.model.UserRole;
import br.com.senac.buscamor.service.ArquivoService;
import br.com.senac.buscamor.service.QuartoService;
import br.com.senac.buscamor.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final QuartoService quartoService;
    private final UsuarioService usuarioService;
    private final ArquivoService arquivoService;

    public AdminController(
        QuartoService quartoService,
        UsuarioService usuarioService,
        ArquivoService arquivoService
    ) {
        this.quartoService = quartoService;
        this.usuarioService = usuarioService;
        this.arquivoService = arquivoService;
    }

    //UPLOAD DE FOTO
    @PostMapping("/upload")
    public ResponseEntity uploadImagem(@RequestParam("arquivo") MultipartFile arquivo) {
        String url = arquivoService.salvarImagemQuarto(arquivo);
        return ResponseEntity.ok(Map.of("imagemUrl", url));
    }

    //GESTÃO DE QUARTOS
    @GetMapping("/quartos")
    public ResponseEntity<List<QuartoExibicaoDTO>> listarTodosQuartos() {
        return ResponseEntity.ok(quartoService.listarTodos());
    }

    @PostMapping("/quartos")
    public ResponseEntity<QuartoExibicaoDTO> cadastrarQuarto(@RequestBody @Valid CadastrarQuartoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(quartoService.cadastrar(dto));
    }

    @PutMapping("/quartos/{id}")
    public ResponseEntity<QuartoExibicaoDTO> atualizarQuarto(
        @PathVariable Long id,
        @RequestBody @Valid CadastrarQuartoDTO dto
    ) {
        return ResponseEntity.ok(quartoService.atualizar(id, dto));
    }

    @PatchMapping("/quartos/{id}/status")
    public ResponseEntity<QuartoExibicaoDTO> alterarStatusQuarto(
        @PathVariable Long id,
        @RequestBody @Valid AtualizarStatusQuartoDTO dto
    ) {
        return ResponseEntity.ok(quartoService.alterarStatus(id, dto.status()));
    }

    //GESTÃO DE FUNCIONÁRIOS E ADMINISTRADORES
    @GetMapping("/funcionarios")
    public ResponseEntity<List<UsuarioPerfil>> listarFuncionarios() {
        return ResponseEntity.ok(usuarioService.listarPorRole(UserRole.FUNC));
    }

    @PostMapping("/funcionarios")
    public ResponseEntity<UsuarioPerfil> cadastrarFuncionario(@RequestBody @Valid CadastroUsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.cadastrarFuncionario(dto));
    }

    @PatchMapping("/usuarios/{id}/status")
    public ResponseEntity<UsuarioPerfil> alterarStatusUsuario(
        @PathVariable Long id,
        @RequestParam boolean ativo
    ) {
        return ResponseEntity.ok(usuarioService.alterarStatus(id, ativo));
    }

    @DeleteMapping("/funcionarios/{id}")
    public ResponseEntity<Void> removerFuncionario(@PathVariable Long id) {
        usuarioService.removerFuncionario(id);
        return ResponseEntity.noContent().build();
    }
}