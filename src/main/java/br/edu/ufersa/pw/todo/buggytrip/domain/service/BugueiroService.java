package br.edu.ufersa.pw.todo.buggytrip.domain.service;

import br.edu.ufersa.pw.todo.buggytrip.api.dtos.Bugueiro.BugueiroRequest;
import br.edu.ufersa.pw.todo.buggytrip.api.dtos.Bugueiro.BugueiroResponse;
import br.edu.ufersa.pw.todo.buggytrip.api.dtos.Pagination.PageResponse;
import br.edu.ufersa.pw.todo.buggytrip.api.exceptions.ConflictException;
import br.edu.ufersa.pw.todo.buggytrip.api.exceptions.NotFoundException;
import br.edu.ufersa.pw.todo.buggytrip.domain.entities.Bugueiro;
import br.edu.ufersa.pw.todo.buggytrip.domain.entities.Perfil;
import br.edu.ufersa.pw.todo.buggytrip.domain.enuns.EnumUsuario;
import br.edu.ufersa.pw.todo.buggytrip.domain.repositories.BugueiroRepository;
import br.edu.ufersa.pw.todo.buggytrip.domain.repositories.EnderecoBugueiroRepository;
import br.edu.ufersa.pw.todo.buggytrip.domain.repositories.PerfilRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class BugueiroService {
    private static final Logger logger = LoggerFactory.getLogger(BugueiroService.class);
    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "id", "nome", "email", "telefone", "dataCriacao", "dataAtualizacao");

    private final BugueiroRepository bugueiroRepository;
    private final EnderecoBugueiroRepository enderecoRepository;
    private final PerfilRepository perfilRepository;

    public BugueiroService(
            BugueiroRepository bugueiroRepository,
            EnderecoBugueiroRepository enderecoRepository,
            PerfilRepository perfilRepository) {
        this.bugueiroRepository = bugueiroRepository;
        this.enderecoRepository = enderecoRepository;
        this.perfilRepository = perfilRepository;
    }

    @Transactional
    public BugueiroResponse criar(BugueiroRequest request) {
        if (bugueiroRepository.existsByEmailIgnoreCase(request.email().trim()))
            throw new ConflictException("E-mail já cadastrado");

        var bugueiro = new Bugueiro();
        copiarDados(request, bugueiro);
        bugueiro.setPerfil(buscarPerfilBugueiro());
        var salvo = bugueiroRepository.save(bugueiro);
        logger.info("Buggy driver created buggyDriverId={}", salvo.getId());
        return toResponse(salvo);
    }

    @Transactional
    public BugueiroResponse atualizar(Long bugueiroId, BugueiroRequest request) {
        var bugueiro = get(bugueiroId);
        var emailExistente = bugueiroRepository.findByEmailIgnoreCase(request.email().trim());
        if (emailExistente.isPresent() && !emailExistente.get().getId().equals(bugueiroId))
            throw new ConflictException("E-mail já cadastrado");

        copiarDados(request, bugueiro);
        var salvo = bugueiroRepository.save(bugueiro);
        logger.info("Buggy driver updated buggyDriverId={}", salvo.getId());
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public BugueiroResponse buscar(Long bugueiroId) {
        return toResponse(get(bugueiroId));
    }

    @Transactional(readOnly = true)
    public PageResponse<BugueiroResponse> listar(Pageable pageable) {
        var page = bugueiroRepository.findAll(validarOrdenacao(pageable)).map(this::toResponse);
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    @Transactional
    public void remover(Long bugueiroId) {
        var bugueiro = get(bugueiroId);
        if (enderecoRepository.existsByBugueiro_Id(bugueiroId))
            throw new ConflictException("Não é possível remover bugueiro com endereços associados");
        bugueiroRepository.delete(bugueiro);
        logger.info("Buggy driver deleted buggyDriverId={}", bugueiroId);
    }

    @Transactional(readOnly = true)
    public Bugueiro get(Long bugueiroId) {
        return bugueiroRepository.findById(bugueiroId)
                .orElseThrow(() -> new NotFoundException("Bugueiro não encontrado: " + bugueiroId));
    }

    private Perfil buscarPerfilBugueiro() {
        return perfilRepository.findByNome("BUGUEIRO")
                .filter(perfil -> perfil.getPermissoes() == EnumUsuario.BUGUEIRO)
                .orElseThrow(() -> new NotFoundException("Perfil BUGUEIRO não encontrado"));
    }

    private Pageable validarOrdenacao(Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getSort().isUnsorted()) {
            return pageable;
        }
        if (pageable.getSort().stream().anyMatch(order -> !SORTABLE_FIELDS.contains(order.getProperty()))) {
            logger.warn("Unsupported buggy driver sort field; using id sort");
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));
        }
        return pageable;
    }

    private void copiarDados(BugueiroRequest source, Bugueiro target) {
        target.setNome(source.nome().trim());
        target.setEmail(source.email().trim().toLowerCase());
        target.setTelefone(source.telefone() == null || source.telefone().isBlank()
                ? null : source.telefone().trim());
    }

    private BugueiroResponse toResponse(Bugueiro bugueiro) {
        return new BugueiroResponse(bugueiro.getId(), bugueiro.getNome(), bugueiro.getEmail(),
                bugueiro.getTelefone(), bugueiro.getPerfil().getId(),
                bugueiro.getDataCriacao(), bugueiro.getDataAtualizacao());
    }
}
