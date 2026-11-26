package cl.duoc.catdog.service;

import cl.duoc.catdog.dto.MensajeRequest;
import cl.duoc.catdog.dto.MensajeResponse;
import cl.duoc.catdog.exception.RecursoNoEncontradoException;
import cl.duoc.catdog.model.MensajeContacto;
import cl.duoc.catdog.repository.MensajeContactoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MensajeService {

    private final MensajeContactoRepository repository;

    public MensajeService(MensajeContactoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MensajeResponse crear(MensajeRequest datos) {
        MensajeContacto mensaje = new MensajeContacto();
        mensaje.setNombre(datos.nombre().trim());
        mensaje.setCorreo(datos.correo().trim().toLowerCase());
        mensaje.setComentario(datos.comentario().trim());
        return MensajeResponse.desde(repository.save(mensaje));
    }

    @Transactional(readOnly = true)
    public List<MensajeResponse> listar() {
        return repository.findAllByOrderByIdDesc().stream().map(MensajeResponse::desde).toList();
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNoEncontradoException("Mensaje no encontrado");
        }
        repository.deleteById(id);
    }
}
