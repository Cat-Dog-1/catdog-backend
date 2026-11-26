package cl.duoc.catdog.repository;

import cl.duoc.catdog.model.Boleta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    List<Boleta> findAllByOrderByIdDesc();

    List<Boleta> findByUsuarioIdOrderByIdDesc(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);
}
