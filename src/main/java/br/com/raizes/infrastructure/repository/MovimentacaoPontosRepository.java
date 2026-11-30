package br.com.raizes.infrastructure.repository;
import br.com.raizes.domain.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.*;
import java.util.*;

public interface MovimentacaoPontosRepository extends JpaRepository<MovimentacaoPontos,Long> {
 List<MovimentacaoPontos> findByClienteIdOrderByCriadoEmDesc(Long clienteId);
}
