package br.com.senac.buscamor.controller;

//RECEBE CONFIRMAÇÃO DO MERCADO PAGO

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.buscamor.service.PagamentoService;

@RestController
@RequestMapping("/api/webhooks/mercadopago")
public class MercadoPagoWebhookController {

    private final PagamentoService pagamentoService;

    public MercadoPagoWebhookController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    public ResponseEntity<Void> receberNotificacao(
        @RequestParam(name = "data.id", required = false) String dataIdParam,
        @RequestParam(name = "id", required = false) String idParam,
        @RequestParam(name = "type", required = false) String typeParam,
        @RequestBody(required = false) Map<String, Object> body
    ) {
        String paymentId = dataIdParam != null ? dataIdParam : idParam;
        String tipo = typeParam;

        if (body != null) {
            if (tipo == null && body.get("type") != null) {
                tipo = String.valueOf(body.get("type"));
            }
            if (paymentId == null && body.get("data") instanceof Map<?, ?> dataMap) {
                Object idObj = dataMap.get("id");
                if (idObj != null) {
                    paymentId = String.valueOf(idObj);
                }
            }
        }

        if ("payment".equalsIgnoreCase(tipo) && paymentId != null) {
            pagamentoService.processarWebhookMercadoPago(paymentId);
        }

        return ResponseEntity.ok().build();
    }
}
