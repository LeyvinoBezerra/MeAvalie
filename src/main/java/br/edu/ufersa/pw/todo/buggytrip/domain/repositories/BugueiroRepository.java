package br.edu.ufersa.pw.todo.buggytrip.domain.repositories;

import br.edu.ufersa.pw.todo.buggytrip.domain.entities.Bugueiro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BugueiroRepository extends JpaRepository<Bugueiro, Long> {
    Optional<Bugueiro> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
