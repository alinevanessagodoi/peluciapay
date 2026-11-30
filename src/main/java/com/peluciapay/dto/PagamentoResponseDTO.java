
package com.peluciapay.dto;

import java.math.BigDecimal;

public record PagamentoResponseDTO(

        Long id,
        String descricao,
        BigDecimal valor,
        String status,
        String urlPagamento

) {
}

