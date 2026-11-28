package br.com.encomendas.internal.encomenda.service;

import br.com.encomendas.internal.cliente.service.ClienteService;
import br.com.encomendas.internal.encomenda.dto.*;
import br.com.encomendas.internal.encomenda.entity.CapacidadeDiaria;
import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.com.encomendas.internal.encomenda.repository.CapacidadeDiariaRepository;
import br.com.encomendas.internal.encomenda.repository.EncomendaRepository;
import br.com.encomendas.internal.funcionario.service.FuncionarioService;
import br.com.encomendas.internal.produto.service.ProdutoService;
import br.com.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.com.encomendas.internal.funcionario.entity.Funcionario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EncomendaService {
    private final EncomendaRepository encomendaRepository;
    private final CapacidadeDiariaRepository capacidadeRepository;
    private final ClienteService clienteService;
    private final FuncionarioService funcionarioService;
    private final ProdutoService produtoService;

    public EncomendaService(EncomendaRepository encomendaRepository,
                            CapacidadeDiariaRepository capacidadeRepository,
                            ClienteService clienteService,
                            FuncionarioService funcionarioService,
                            ProdutoService produtoService) {
        this.encomendaRepository = encomendaRepository;
        this.capacidadeRepository = capacidadeRepository;
        this.clienteService = clienteService;
        this.funcionarioService = funcionarioService;
        this.produtoService = produtoService;
    }

    @Transactional
    public EncomendaResumoResponse criar(CriarEncomendaRequest request) {
        Encomenda encomenda = new Encomenda(
                clienteService.buscarEntidadePorId(request.clienteId()),
                funcionarioService.buscarEntidadePorId(request.atendenteId()),
                request.canalOrigem(), request.ocasiao(), request.especificacaoInicial());
        return paraResumo(encomendaRepository.save(encomenda));
    }

    @Transactional(readOnly = true)
    public EncomendaResumoResponse buscarPorId(Long id) {
        return paraResumo(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<EncomendaResumoResponse> listar(StatusEncomenda status, Pageable pageable) {
        Page<Encomenda> pagina = status == null
                ? encomendaRepository.findAll(pageable)
                : encomendaRepository.findByStatus(status, pageable);
        return pagina.map(this::paraResumo);
    }

    @Transactional
    public EncomendaResumoResponse adicionarItem(Long id, AdicionarItemRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.adicionarItem(produtoService.buscarEntidadePorId(request.produtoId()),
                request.quantidade(), request.personalizacao(),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse configurarRascunho(Long id, ConfigurarEncomendaRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        Funcionario responsavel = funcionarioService.buscarEntidadePorId(request.responsavelId());
        encomenda.adicionarItem(produtoService.buscarEntidadePorId(request.produtoId()),
                request.quantidade(), request.personalizacao(), responsavel);
        CapacidadeDiaria dia = capacidadeRepository.findByData(request.dataEntrega())
                .orElseGet(() -> capacidadeRepository.save(
                        new CapacidadeDiaria(request.dataEntrega(), request.capacidadeMaxima())));
        encomenda.definirDataEntrega(dia, responsavel);
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse definirPrazo(Long id, DefinirPrazoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        CapacidadeDiaria dia = capacidadeRepository.findByData(request.dataEntrega())
                .orElseGet(() -> capacidadeRepository.save(
                        new CapacidadeDiaria(request.dataEntrega(), request.capacidadeMaxima().intValue())));
        encomenda.definirDataEntrega(dia,
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse confirmar(Long id, AcaoFuncionarioRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.confirmar(funcionarioService.buscarEntidadePorId(request.funcionarioId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse iniciarProducao(Long id, AcaoFuncionarioRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.iniciarProducao(funcionarioService.buscarEntidadePorId(request.funcionarioId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse designarParaProducao(Long id, DesignarProducaoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.designarParaProducao(
                funcionarioService.buscarEntidadePorId(request.operadorId()),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse alterarEspecificacao(Long id, AlterarEspecificacaoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.alterarEspecificacao(request.especificacao(),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse confirmarRevisaoNaProducao(Long id, AcaoFuncionarioRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.confirmarRevisaoNaProducao(
                funcionarioService.buscarEntidadePorId(request.funcionarioId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse marcarComoPronta(Long id, AcaoFuncionarioRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.marcarComoPronta(funcionarioService.buscarEntidadePorId(request.funcionarioId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse registrarEntrega(Long id, AcaoFuncionarioRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.registrarEntrega(funcionarioService.buscarEntidadePorId(request.funcionarioId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse registrarPagamento(Long id, PagamentoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        Funcionario recebidoPor = funcionarioService.buscarEntidadePorId(request.recebidoPorId());
        encomenda.registrarPagamento(request.valor(), request.forma(), recebidoPor);
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse ajustarPercentualSinal(Long id, AjustarSinalRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.ajustarPercentualSinal(request.percentual(),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse anexarArquivo(Long id, AnexarArquivoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.anexarArquivo(request.nomeArquivo(), request.url(),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return paraResumo(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse cancelar(Long id, CancelarEncomendaRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.cancelar(request.motivo(),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return paraResumo(encomenda);
    }

    @Transactional(readOnly = true)
    public Encomenda buscarEntidadePorId(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", id));
    }

    private EncomendaResumoResponse paraResumo(Encomenda encomenda) {
        return new EncomendaResumoResponse(
                encomenda.getId(),
                encomenda.getCliente().getId(),
                encomenda.getCliente().getNome(),
                encomenda.getStatus(),
                encomenda.getDataEntregaPrevista(),
                encomenda.getPontosReservados(),
                encomenda.calcularValorTotal(),
                encomenda.calcularTotalPago(),
                encomenda.calcularSaldoPendente(),
                encomenda.getItens().size(),
                encomenda.getDataCriacao());
    }
}
