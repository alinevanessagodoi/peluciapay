package com.peluciapay.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import com.peluciapay.model.Pagamento;

@Service
public class StripeService {

    private final RestClient restClient;
    private final String baseUrl;


    public StripeService(
            @Value("${stripe.secret-key}") String secretKey,
            @Value("${app.base-url}") String baseUrl) {

        if (!secretKey.startsWith("sk_test_")) {
            throw new IllegalArgumentException(
                    "Utilize apenas credenciais de teste.");
        }

        this.baseUrl = baseUrl.replaceAll("/+$", "");

        this.restClient = RestClient.builder()
                .baseUrl("https://api.stripe.com/v1")
                .defaultHeader("Authorization", "Bearer " + secretKey)
                .build();
    }

    public JsonNode criarSessao(Pagamento pagamento) {

        long valorCentavos = pagamento.getValor()
                .movePointRight(2)
                .longValueExact();

        MultiValueMap<String, String> dados =
                new LinkedMultiValueMap<>();

        dados.add("mode", "payment");
        dados.add("allowed_payment_method_types[0]", "card");

        dados.add("line_items[0][price_data][currency]", "brl");

        dados.add("line_items[0][price_data][product_data][name]",
                pagamento.getDescricao());

        dados.add("line_items[0][price_data][unit_amount]",
                String.valueOf(valorCentavos));

        dados.add("line_items[0][quantity]", "1");

        dados.add("customer_email",
                pagamento.getEmailCliente());

        dados.add("client_reference_id",
                pagamento.getId().toString());

        dados.add("success_url",
                baseUrl + "/sucesso.html?session_id={CHECKOUT_SESSION_ID}");

        dados.add("cancel_url",
                baseUrl + "/cancelado.html");

        return restClient.post()
                .uri("/checkout/sessions")
                .header("Idempotency-Key",
                        "peluciapay-" + pagamento.getId())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(dados)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode consultarSessao(String idSessao) {

        return restClient.get()
                .uri("/checkout/sessions/{id}", idSessao)
                .retrieve()
                .body(JsonNode.class);
    }


}

