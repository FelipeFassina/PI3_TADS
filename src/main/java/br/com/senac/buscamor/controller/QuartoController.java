package br.com.senac.buscamor.controller;

//Consultas de disponibilidade e vitrine
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.buscamor.dto.response.QuartoExibicaoDTO;
import br.com.senac.buscamor.service.QuartoService;

@RestController
@RequestMapping("/api/quartos")
public class QuartoController {

    private final QuartoService quartoService;

    public QuartoController(QuartoService quartoService) {
        this.quartoService = quartoService;
    }

    @GetMapping
    public ResponseEntity<List<QuartoExibicaoDTO>> listarAtivos() {
        return ResponseEntity.ok(quartoService.listarAtivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuartoExibicaoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(quartoService.buscarPorId(id));
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<QuartoExibicaoDTO>> buscarDisponiveis(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkIn,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkOut
    ) {
        return ResponseEntity.ok(quartoService.buscarDisponiveis(checkIn, checkOut));
    }
}
