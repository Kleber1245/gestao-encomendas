package br.com.encomendas.internal.cliente.service;

import br.com.encomendas.internal.cliente.dto.AtualizarContatoRequest;
import br.com.encomendas.internal.cliente.dto.CriarClienteRequest;
import br.com.encomendas.internal.cliente.dto.ClienteResumoResponse;
import br.com.encomendas.internal.cliente.entity.Cliente;
import br.com.encomendas.internal.cliente.repository.ClienteRepository;
import br.com.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.com.encomendas.shared.exception.RegraNegocioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {
    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ClienteResumoResponse criar(CriarClienteRequest request) {
        if (request.documento() != null && !request.documento().isBlank()
                && repository.existsByDocumento(request.documento().trim())) {
            throw new RegraNegocioException("Já existe um cliente com este documento");
        }
        Cliente cliente = new Cliente(request.nome(), request.telefone(), request.email(),
                request.documento(), request.tipo());
        return paraResumo(repository.save(cliente));
    }

    @Transactional(readOnly = true)
    public ClienteResumoResponse buscarPorId(Long id) {
        return paraResumo(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<ClienteResumoResponse> listar(String nome, Pageable pageable) {
        Page<Cliente> pagina = nome == null || nome.isBlank()
                ? repository.findAll(pageable)
                : repository.findByNomeContainingIgnoreCase(nome.trim(), pageable);
        return pagina.map(this::paraResumo);
    }

    @Transactional
    public ClienteResumoResponse atualizarContato(Long id, AtualizarContatoRequest request) {
        Cliente cliente = buscarEntidadePorId(id);
        cliente.atualizarContato(request.telefone(), request.email());
        return paraResumo(cliente);
    }

    @Transactional(readOnly = true)
    public Cliente buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private ClienteResumoResponse paraResumo(Cliente cliente) {
        return new ClienteResumoResponse(cliente.getId(), cliente.getNome(), cliente.getTelefone(),
                cliente.getEmail(), cliente.getDocumento(), cliente.getTipo(), cliente.getDataCadastro());
    }
}
