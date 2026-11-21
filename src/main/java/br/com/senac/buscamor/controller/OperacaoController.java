package br.com.senac.buscamor.controller;

//PAINEL DE FUNC E ADMIN

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.buscamor.dto.response.ReservaResumoDTO;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.service.ReservaService;

@RestController
@RequestMapping("/api/operacao")
public class OperacaoController {

    private final ReservaService reservaService;

    public OperacaoController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/reservas")
    public ResponseEntity<List<ReservaResumoDTO>> listarTodasReservas() {
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    @PatchMapping("/reservas/{id}/checkin")
    public ResponseEntity<ReservaResumoDTO> checkIn(
        @PathVariable Long id,
        @AuthenticationPrincipal Usuario funcionario
    ) {
        return ResponseEntity.ok(reservaService.realizarCheckIn(id, funcionario));
    }

    @PatchMapping("/reservas/{id}/checkout")
    public ResponseEntity<ReservaResumoDTO> checkOut(
        @PathVariable Long id,
        @AuthenticationPrincipal Usuario funcionario
    ) {
        return ResponseEntity.ok(reservaService.realizarCheckOut(id, funcionario));
    }
}
