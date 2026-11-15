package br.edu.ufersa.pw.todo.buggytrip.api.controllers;

import br.edu.ufersa.pw.todo.buggytrip.api.dtos.Bugueiro.BugueiroRequest;
import br.edu.ufersa.pw.todo.buggytrip.api.dtos.Bugueiro.BugueiroResponse;
import br.edu.ufersa.pw.todo.buggytrip.api.dtos.Pagination.PageResponse;
import br.edu.ufersa.pw.todo.buggytrip.domain.service.BugueiroService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bugueiros")
@Tag(name = "Bugueiros")
public class BugueiroController {
    private final BugueiroService bugueiroService;

    public BugueiroController(BugueiroService bugueiroService) {
        this.bugueiroService = bugueiroService;
    }

    @PostMapping
    public ResponseEntity<BugueiroResponse> criar(@Valid @RequestBody BugueiroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bugueiroService.criar(request));
    }

    @GetMapping("/{id}")
    public BugueiroResponse buscar(@PathVariable("id") Long bugueiroId) {
        return bugueiroService.buscar(bugueiroId);
    }

    @GetMapping
    public PageResponse<BugueiroResponse> listar(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return bugueiroService.listar(pageable);
    }

    @PutMapping("/{id}")
    public BugueiroResponse atualizar(
            @PathVariable("id") Long bugueiroId,
            @Valid @RequestBody BugueiroRequest request) {
        return bugueiroService.atualizar(bugueiroId, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable("id") Long bugueiroId) {
        bugueiroService.remover(bugueiroId);
    }
}
