package br.com.senac.buscamor.controller;

//RESERVA DOS CLIENTES LOGADOS

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.buscamor.dto.request.NovaReservaDTO;
import br.com.senac.buscamor.dto.response.ReservaResumoDTO;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.service.ReservaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResumoDTO> criar(
        @RequestBody @Valid NovaReservaDTO dto,
        @AuthenticationPrincipal Usuario cliente
    ) {
        ReservaResumoDTO criada = reservaService.criarReserva(dto, cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping("/minhas")
    public ResponseEntity<List<ReservaResumoDTO>> minhasReservas(@AuthenticationPrincipal Usuario cliente) {
        return ResponseEntity.ok(reservaService.listarMinhasReservas(cliente));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ReservaResumoDTO> cancelar(
        @PathVariable Long id,
        @AuthenticationPrincipal Usuario usuario
    ) {
        return ResponseEntity.ok(reservaService.cancelar(id, usuario));
    }
}
