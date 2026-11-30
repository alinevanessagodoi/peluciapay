
package com.peluciapay.controller;

import com.peluciapay.dto.PagamentoRequestDTO;
import com.peluciapay.dto.PagamentoResponseDTO;
import com.peluciapay.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(
            PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponseDTO criarPagamento(
            @Valid @RequestBody PagamentoRequestDTO dto) {

        return pagamentoService.criarPagamento(dto);
    }

    @GetMapping("/sessao/{idSessao}")
    public PagamentoResponseDTO consultarPagamento(
            @PathVariable String idSessao) {

        return pagamentoService.consultarPagamento(idSessao);
    }

}
