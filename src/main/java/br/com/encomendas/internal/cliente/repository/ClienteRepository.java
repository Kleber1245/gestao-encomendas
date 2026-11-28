package br.com.encomendas.internal.cliente.repository;

import br.com.encomendas.internal.cliente.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByDocumento(String documento);
    Page<Cliente> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
}