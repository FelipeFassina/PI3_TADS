package br.com.senac.buscamor.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.senac.buscamor.dto.request.CriarPagamentoDTO;
import br.com.senac.buscamor.dto.response.PagamentoCheckoutResponseDTO;
import br.com.senac.buscamor.dto.response.PagamentoStatusResponseDTO;
import br.com.senac.buscamor.mapper.PagamentoMapper;
import br.com.senac.buscamor.model.MetodoPagamento;
import br.com.senac.buscamor.model.Pagamento;
import br.com.senac.buscamor.model.Reserva;
import br.com.senac.buscamor.model.StatusPagamento;
import br.com.senac.buscamor.model.StatusReserva;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.repository.PagamentoRepository;
import br.com.senac.buscamor.repository.ReservaRepository;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final ReservaRepository reservaRepository;
    private final ReservaService reservaService;
    private final MercadoPagoService mercadoPagoService;
    private final PagamentoMapper pagamentoMapper;

    public PagamentoService(
        PagamentoRepository pagamentoRepository,
        ReservaRepository reservaRepository,
        ReservaService reservaService,
        MercadoPagoService mercadoPagoService,
        PagamentoMapper pagamentoMapper
    ) {
        this.pagamentoRepository = pagamentoRepository;
        this.reservaRepository = reservaRepository;
        this.reservaService = reservaService;
        this.mercadoPagoService = mercadoPagoService;
        this.pagamentoMapper = pagamentoMapper;
    }

    @Transactional
    public PagamentoCheckoutResponseDTO iniciarPagamento(CriarPagamentoDTO dto, Usuario cliente) {
        Reserva reserva = reservaService.buscarEntidadePorId(dto.reservaId());

        if (!reserva.getUsuario().getId().equals(cliente.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta reserva pertence a outro usuário.");
        }

        if (reserva.getStatus() != StatusReserva.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas reservas PENDENTES podem iniciar pagamento.");
        }

        String externalRef = "RES-" + reserva.getId() + "-" + UUID.randomUUID().toString().substring(0, 8);
        String titulo = "Reserva Suíte " + reserva.getQuarto().getNumero() + " - " + reserva.getQuarto().getNome();

        var preferencia = mercadoPagoService.criarCheckout(
            titulo,
            reserva.getValorTotal(),
            externalRef,
            cliente.getEmail()
        );

        Pagamento pagamento = new Pagamento();
        pagamento.setReserva(reserva);
        pagamento.setValor(reserva.getValorTotal());
        pagamento.setStatus(StatusPagamento.PENDENTE);
        pagamento.setExternalReference(externalRef);
        pagamento.setMpOrderId(preferencia.id());

        Pagamento salvo = pagamentoRepository.save(pagamento);

        return new PagamentoCheckoutResponseDTO(
            salvo.getId(),
            preferencia.checkoutUrl(),
            salvo.getStatus().name()
        );
    }

    @Transactional
    public void processarWebhookMercadoPago(String paymentId) {
        Map<String, Object> dadosMP = mercadoPagoService.consultarPagamento(paymentId);
        if (dadosMP == null) return;

        String statusMP = String.valueOf(dadosMP.get("status"));
        String externalRef = String.valueOf(dadosMP.get("external_reference"));
        String paymentType = String.valueOf(dadosMP.get("payment_type_id"));

        Pagamento pagamento = pagamentoRepository.findByExternalReference(externalRef).orElse(null);
        if (pagamento == null) return;

        pagamento.setCodigoTransacao(paymentId);
        pagamento.setMetodo(mapearMetodoPagamento(paymentType));

        if ("approved".equalsIgnoreCase(statusMP)) {
            pagamento.setStatus(StatusPagamento.APROVADO);
            pagamento.setPagoEm(LocalDateTime.now());

            Reserva reserva = pagamento.getReserva();
            if (reserva.getStatus() == StatusReserva.PENDENTE) {
                reserva.setStatus(StatusReserva.CONFIRMADA);
                reservaRepository.save(reserva);
            }
        } else if ("rejected".equalsIgnoreCase(statusMP) || "cancelled".equalsIgnoreCase(statusMP)) {
            pagamento.setStatus(StatusPagamento.RECUSADO);
        }

        pagamentoRepository.save(pagamento);
    }

    public List<PagamentoStatusResponseDTO> listarPorReserva(Long reservaId) {
        return pagamentoRepository.findByReservaIdOrderByCriadoEmDesc(reservaId).stream()
            .map(pagamentoMapper::toStatusDTO)
            .toList();
    }

    private MetodoPagamento mapearMetodoPagamento(String paymentType) {
        if (paymentType == null) return null;
        return switch (paymentType.toLowerCase()) {
            case "bank_transfer", "pix" -> MetodoPagamento.values()[0];
            default -> {
                for (MetodoPagamento m : MetodoPagamento.values()) {
                    if (m.name().equalsIgnoreCase(paymentType)
                        || (paymentType.contains("credit") && m.name().contains("CREDITO"))
                        || (paymentType.contains("debit") && m.name().contains("DEBITO"))) {
                        yield m;
                    }
                }
                yield MetodoPagamento.values()[0];
            }
        };
    }
}
