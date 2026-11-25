package br.com.senac.buscamor.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MercadoPagoService {

    @Value("${mercadopago.access.token}")
    private String accessToken;

    @Value("${mercadopago.webhook.url}")
    private String webhookUrl;

    @Value("${frontend.url}")
    private String frontendUrl;

    private final RestClient restClient = RestClient.create("https://api.mercadopago.com");

    public record PreferenciaMP(String id, String checkoutUrl) {}

public PreferenciaMP criarCheckout(String tituloItem, BigDecimal valor, String externalReference, String emailPagador) {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("items", List.of(Map.of(
            "title", tituloItem,
            "quantity", 1,
            "currency_id", "BRL",
            "unit_price", valor
        )));
        body.put("external_reference", externalReference);
        body.put("back_urls", Map.of(
            "success", frontendUrl + "/confirmacao.html?status=aprovado",
            "failure", frontendUrl + "/confirmacao.html?status=recusado",
            "pending", frontendUrl + "/confirmacao.html?status=pendente"
        ));

        if (webhookUrl != null && webhookUrl.startsWith("https://") && !webhookUrl.contains("seu-tunel-ngrok")) {
            body.put("notification_url", webhookUrl);
        }

        try {
            Map<String, Object> response = restClient.post()
                .uri("/checkout/preferences")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

            if (response == null || !response.containsKey("init_point")) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta inválida do Mercado Pago ao criar checkout.");
            }

            String prefId = String.valueOf(response.get("id"));
            String checkoutUrl = String.valueOf(response.get("init_point"));
            return new PreferenciaMP(prefId, checkoutUrl);

        } catch (org.springframework.web.client.RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Mercado Pago recusou: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Erro ao comunicar com o Mercado Pago: " + e.getMessage());
        }
    }

    public Map<String, Object> consultarPagamento(String paymentId) {
        try {
            return restClient.get()
                .uri("/v1/payments/{id}", paymentId)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Erro ao consultar pagamento no Mercado Pago: " + e.getMessage());
        }
    }
}
