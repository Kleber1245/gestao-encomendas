package br.com.encomendas.internal.encomenda.controller;

import br.com.encomendas.internal.encomenda.dto.*;
import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.com.encomendas.internal.encomenda.service.EncomendaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/encomendas")
public class EncomendaController {
    private final EncomendaService service;

    public EncomendaController(EncomendaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EncomendaResumoResponse> criar(@Valid @RequestBody CriarEncomendaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncomendaResumoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<EncomendaResumoResponse>> listar(
            @RequestParam(required = false) StatusEncomenda status,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.listar(status, pageable));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<EncomendaResumoResponse> adicionarItem(
            @PathVariable Long id, @Valid @RequestBody AdicionarItemRequest request) {
        return ResponseEntity.ok(service.adicionarItem(id, request));
    }

    @PostMapping("/{id}/configuracao-inicial")
    public ResponseEntity<EncomendaResumoResponse> configurarRascunho(
            @PathVariable Long id, @Valid @RequestBody ConfigurarEncomendaRequest request) {
        return ResponseEntity.ok(service.configurarRascunho(id, request));
    }

    @PatchMapping("/{id}/prazo")
    public ResponseEntity<EncomendaResumoResponse> definirPrazo(
            @PathVariable Long id, @Valid @RequestBody DefinirPrazoRequest request) {
        return ResponseEntity.ok(service.definirPrazo(id, request));
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<EncomendaResumoResponse> confirmar(
            @PathVariable Long id, @Valid @RequestBody AcaoFuncionarioRequest request) {
        return ResponseEntity.ok(service.confirmar(id, request));
    }

    @PostMapping("/{id}/iniciar-producao")
    public ResponseEntity<EncomendaResumoResponse> iniciarProducao(
            @PathVariable Long id, @Valid @RequestBody AcaoFuncionarioRequest request) {
        return ResponseEntity.ok(service.iniciarProducao(id, request));
    }

    @PostMapping("/{id}/equipe")
    public ResponseEntity<EncomendaResumoResponse> designarParaProducao(
            @PathVariable Long id, @Valid @RequestBody DesignarProducaoRequest request) {
        return ResponseEntity.ok(service.designarParaProducao(id, request));
    }

    @PatchMapping("/{id}/especificacao")
    public ResponseEntity<EncomendaResumoResponse> alterarEspecificacao(
            @PathVariable Long id, @Valid @RequestBody AlterarEspecificacaoRequest request) {
        return ResponseEntity.ok(service.alterarEspecificacao(id, request));
    }

    @PostMapping("/{id}/confirmar-revisao")
    public ResponseEntity<EncomendaResumoResponse> confirmarRevisaoNaProducao(
            @PathVariable Long id, @Valid @RequestBody AcaoFuncionarioRequest request) {
        return ResponseEntity.ok(service.confirmarRevisaoNaProducao(id, request));
    }

    @PostMapping("/{id}/pronta")
    public ResponseEntity<EncomendaResumoResponse> marcarPronta(
            @PathVariable Long id, @Valid @RequestBody AcaoFuncionarioRequest request) {
        return ResponseEntity.ok(service.marcarComoPronta(id, request));
    }

    @PostMapping("/{id}/entrega")
    public ResponseEntity<EncomendaResumoResponse> registrarEntrega(
            @PathVariable Long id, @Valid @RequestBody AcaoFuncionarioRequest request) {
        return ResponseEntity.ok(service.registrarEntrega(id, request));
    }

    @PostMapping("/{id}/pagamentos")
    public ResponseEntity<EncomendaResumoResponse> registrarPagamento(
            @PathVariable Long id, @Valid @RequestBody PagamentoRequest request) {
        return ResponseEntity.ok(service.registrarPagamento(id, request));
    }

    @PatchMapping("/{id}/percentual-sinal")
    public ResponseEntity<EncomendaResumoResponse> ajustarPercentualSinal(
            @PathVariable Long id, @Valid @RequestBody AjustarSinalRequest request) {
        return ResponseEntity.ok(service.ajustarPercentualSinal(id, request));
    }

    @PostMapping("/{id}/anexos")
    public ResponseEntity<EncomendaResumoResponse> anexarArquivo(
            @PathVariable Long id, @Valid @RequestBody AnexarArquivoRequest request) {
        return ResponseEntity.ok(service.anexarArquivo(id, request));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<EncomendaResumoResponse> cancelar(
            @PathVariable Long id, @Valid @RequestBody CancelarEncomendaRequest request) {
        return ResponseEntity.ok(service.cancelar(id, request));
    }
}
