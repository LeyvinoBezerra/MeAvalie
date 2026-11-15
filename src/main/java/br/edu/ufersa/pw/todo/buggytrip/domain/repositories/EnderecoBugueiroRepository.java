package br.edu.ufersa.pw.todo.buggytrip.domain.repositories;

import br.edu.ufersa.pw.todo.buggytrip.domain.entities.EnderecoBugueiro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnderecoBugueiroRepository extends JpaRepository<EnderecoBugueiro, Long> {
    boolean existsByBugueiro_Id(Long bugueiroId);
}
