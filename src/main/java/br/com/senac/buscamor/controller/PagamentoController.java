package br.com.senac.buscamor.controller;

//GERA LINK DO MERCADO PAGO E CONSULTAS DO STATUS
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.buscamor.dto.request.CriarPagamentoDTO;
import br.com.senac.buscamor.dto.response.PagamentoCheckoutResponseDTO;
import br.com.senac.buscamor.dto.response.PagamentoStatusResponseDTO;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.service.PagamentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<PagamentoCheckoutResponseDTO> criarCheckout(
        @RequestBody @Valid CriarPagamentoDTO dto,
        @AuthenticationPrincipal Usuario cliente
    ) {
        return ResponseEntity.ok(pagamentoService.iniciarPagamento(dto, cliente));
    }

    @GetMapping("/reserva/{reservaId}")
    public ResponseEntity<List<PagamentoStatusResponseDTO>> listarPorReserva(@PathVariable Long reservaId) {
        return ResponseEntity.ok(pagamentoService.listarPorReserva(reservaId));
    }
}
