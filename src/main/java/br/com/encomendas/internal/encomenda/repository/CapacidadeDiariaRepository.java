package br.com.encomendas.internal.encomenda.repository;

import br.com.encomendas.internal.encomenda.entity.CapacidadeDiaria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface CapacidadeDiariaRepository extends JpaRepository<CapacidadeDiaria, Long> {
    Optional<CapacidadeDiaria> findByData(LocalDate data);
}
