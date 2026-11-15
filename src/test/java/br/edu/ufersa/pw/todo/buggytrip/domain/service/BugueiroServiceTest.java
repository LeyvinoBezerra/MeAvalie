package br.edu.ufersa.pw.todo.buggytrip.domain.service;

import br.edu.ufersa.pw.todo.buggytrip.api.dtos.Bugueiro.BugueiroRequest;
import br.edu.ufersa.pw.todo.buggytrip.api.exceptions.ConflictException;
import br.edu.ufersa.pw.todo.buggytrip.domain.entities.Perfil;
import br.edu.ufersa.pw.todo.buggytrip.domain.enuns.EnumUsuario;
import br.edu.ufersa.pw.todo.buggytrip.domain.repositories.BugueiroRepository;
import br.edu.ufersa.pw.todo.buggytrip.domain.repositories.EnderecoBugueiroRepository;
import br.edu.ufersa.pw.todo.buggytrip.domain.repositories.PerfilRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BugueiroServiceTest {
    @Mock
    BugueiroRepository bugueiroRepository;
    @Mock
    PerfilRepository perfilRepository;
    @Mock
    EnderecoBugueiroRepository enderecoRepository;
    BugueiroService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new BugueiroService(bugueiroRepository, enderecoRepository, perfilRepository);
    }

    @Test
    void criaBugueiroComDadosNormalizadosEPerfilDeBugueiro() {
        var request = new BugueiroRequest("  Ana  ", "ANA@TEST.COM", " 123 ");
        var perfil = perfilBugueiro();
        when(bugueiroRepository.existsByEmailIgnoreCase("ANA@TEST.COM")).thenReturn(false);
        when(perfilRepository.findByNome("BUGUEIRO")).thenReturn(Optional.of(perfil));
        when(bugueiroRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.criar(request);

        var saved = ArgumentCaptor.forClass(br.edu.ufersa.pw.todo.buggytrip.domain.entities.Bugueiro.class);
        verify(bugueiroRepository).save(saved.capture());
        assertEquals("Ana", saved.getValue().getNome());
        assertEquals("ana@test.com", saved.getValue().getEmail());
        assertEquals("123", saved.getValue().getTelefone());
        assertSame(perfil, saved.getValue().getPerfil());
        assertEquals("ana@test.com", response.email());
    }

    @Test
    void rejeitaEmailDuplicado() {
        var request = new BugueiroRequest("Ana", "ana@test.com", null);
        when(bugueiroRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.criar(request));
        verifyNoInteractions(perfilRepository);
        verify(bugueiroRepository, never()).save(any());
    }

    @Test
    void usaOrdenacaoSeguraQuandoCampoDeOrdenacaoEInvalido() {
        when(bugueiroRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        service.listar(PageRequest.of(0, 5, Sort.by("perfil.permissoes")));

        var pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(bugueiroRepository).findAll(pageable.capture());
        assertEquals("id", pageable.getValue().getSort().getOrderFor("id").getProperty());
    }

    @Test
    void naoRemoveBugueiroComEnderecoAssociado() {
        var bugueiro = new br.edu.ufersa.pw.todo.buggytrip.domain.entities.Bugueiro();
        when(bugueiroRepository.findById(1L)).thenReturn(Optional.of(bugueiro));
        when(enderecoRepository.existsByBugueiro_Id(1L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.remover(1L));
        verify(bugueiroRepository, never()).delete(any());
    }

    private Perfil perfilBugueiro() {
        var perfil = new Perfil();
        perfil.setNome("BUGUEIRO");
        perfil.setPermissoes(EnumUsuario.BUGUEIRO);
        return perfil;
    }
}
