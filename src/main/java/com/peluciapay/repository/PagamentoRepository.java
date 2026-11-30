
package com.peluciapay.repository;

import com.peluciapay.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PagamentoRepository
        extends JpaRepository<Pagamento, Long> {

    Optional<Pagamento> findByIdTransacao(String idTransacao);
}

