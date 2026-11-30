
package com.peluciapay.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PagamentoRequestDTO(

        @NotBlank(message = "Informe o nome do cliente.")
        @Size(max = 150)
        String nomeCliente,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "Informe um e-mail valido.")
        @Size(max = 150)
        String emailCliente

) {
}

