
package com.peluciapay.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.peluciapay.dto.PagamentoRequestDTO;
import com.peluciapay.dto.PagamentoResponseDTO;
import com.peluciapay.model.Pagamento;
import com.peluciapay.repository.PagamentoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final StripeService stripeService;

    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            StripeService stripeService) {

        this.pagamentoRepository = pagamentoRepository;
        this.stripeService = stripeService;
    }

    public PagamentoResponseDTO criarPagamento(
            PagamentoRequestDTO dto) {

        Pagamento pagamento = new Pagamento();

        pagamento.setNomeCliente(dto.nomeCliente());
        pagamento.setEmailCliente(dto.emailCliente());
        pagamento.setDescricao("Reserva de evento PeluciaPay");
        pagamento.setValor(new BigDecimal("100.00"));
        pagamento.setStatus("PENDENTE");
        pagamento.setDataCriacao(LocalDateTime.now());

        pagamento = pagamentoRepository.save(pagamento);

        JsonNode sessao;

        try {
            sessao = stripeService.criarSessao(pagamento);

            pagamento.setIdTransacao(
                    sessao.get("id").asText());

        } catch (RuntimeException e) {

            pagamento.setStatus("ERRO_INTEGRACAO");
            pagamentoRepository.save(pagamento);

            throw new IllegalStateException(
                    "Nao foi possivel iniciar o pagamento.", e);
        }

        pagamentoRepository.save(pagamento);

        return new PagamentoResponseDTO(
                pagamento.getId(),
                pagamento.getDescricao(),
                pagamento.getValor(),
                pagamento.getStatus(),
                sessao.get("url").asText()
        );
    }

    public PagamentoResponseDTO consultarPagamento(String idSessao) {

        Pagamento pagamento = pagamentoRepository
                .findByIdTransacao(idSessao)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pagamento nao encontrado."));

        JsonNode sessao = stripeService.consultarSessao(idSessao);

        String statusPagamento =
                sessao.path("payment_status").asText();

        String statusSessao =
                sessao.path("status").asText();

        long valorEsperado = pagamento.getValor()
                .movePointRight(2)
                .longValueExact();

        if (!idSessao.equals(sessao.path("id").asText())
                || valorEsperado != sessao.path("amount_total").asLong(-1)
                || !"brl".equals(sessao.path("currency").asText())
                || !pagamento.getId().toString().equals(
                sessao.path("client_reference_id").asText())
                || !sessao.has("livemode")
                || sessao.path("livemode").asBoolean(true)) {

            throw new IllegalStateException(
                    "Dados da transacao inconsistentes.");
        }

        if ("paid".equals(statusPagamento)) {

            pagamento.setStatus("APROVADO");

        } else if ("expired".equals(statusSessao)) {

            pagamento.setStatus("EXPIRADO");

        } else {

            pagamento.setStatus("PENDENTE");
        }

        pagamentoRepository.save(pagamento);

        return new PagamentoResponseDTO(
                pagamento.getId(),
                pagamento.getDescricao(),
                pagamento.getValor(),
                pagamento.getStatus(),
                null
        );
    }

}
