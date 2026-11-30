package br.com.raizes.infrastructure.repository;

import br.com.raizes.domain.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido,Long>, JpaSpecificationExecutor<Pedido> {
 Optional<Pedido> findByIdempotencyKey(String key);
 @EntityGraph(attributePaths={"itens", "itens.produto"})
 @Query("select p from Pedido p where p.id=:id")
 Optional<Pedido> detalhar(@Param("id") Long id);
}
