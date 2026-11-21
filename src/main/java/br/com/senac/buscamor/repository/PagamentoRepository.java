package br.com.senac.buscamor.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.senac.buscamor.model.Pagamento;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    Optional<Pagamento> findByExternalReference(String externalReference);
    Optional<Pagamento> findByMpOrderId(String mpOrderId);
    List<Pagamento> findByReservaIdOrderByCriadoEmDesc(Long reservaId);
}
