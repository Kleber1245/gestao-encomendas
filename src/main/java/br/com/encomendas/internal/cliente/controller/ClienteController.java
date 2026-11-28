package br.com.encomendas.internal.cliente.controller;

import br.com.encomendas.internal.cliente.dto.CriarClienteRequest;
import br.com.encomendas.internal.cliente.dto.AtualizarContatoRequest;
import br.com.encomendas.internal.cliente.dto.ClienteResumoResponse;
import br.com.encomendas.internal.cliente.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<ClienteResumoResponse> cadastrar(@Valid @RequestBody CriarClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResumoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<ClienteResumoResponse>> listar(
            @RequestParam(required = false) String nome,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(clienteService.listar(nome, pageable));
    }

    @PatchMapping("/{id}/contato")
    public ResponseEntity<ClienteResumoResponse> atualizarContato(
            @PathVariable Long id, @Valid @RequestBody AtualizarContatoRequest request) {
        return ResponseEntity.ok(clienteService.atualizarContato(id, request));
    }
}