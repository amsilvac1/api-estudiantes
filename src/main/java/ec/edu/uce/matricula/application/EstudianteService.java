package ec.edu.uce.matricula.application;

import java.util.List;
import java.util.Optional;

import ec.edu.uce.matricula.application.representation.EstudianteRepresentation;
import ec.edu.uce.matricula.domain.Estudiante;
import ec.edu.uce.matricula.infrastructure.EstudianteRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class EstudianteService {

    @Inject
    EstudianteRepository estudianteRepository;

    public List<EstudianteRepresentation> listarTodos() {
        return this.estudianteRepository.listAll()
                .stream()
                .map(this::toRepresentation)
                .toList();
    }

    public Optional<EstudianteRepresentation> consultarPorId(Long id) {
        return this.estudianteRepository.findByIdOptional(id)
                .map(this::toRepresentation);
    }

    public boolean existeCorreo(String correo) {
        return this.estudianteRepository.findByCorreo(correo).isPresent();
    }

    public boolean existeCorreoEnOtroEstudiante(String correo, Long idActual) {
        return this.estudianteRepository.findByCorreo(correo)
                .filter(est -> !est.id.equals(idActual))
                .isPresent();
    }

    @Transactional
    public EstudianteRepresentation crear(EstudianteRepresentation dto) {
        Estudiante entity = new Estudiante();
        entity.nombre = dto.nombre.trim();
        entity.apellido = dto.apellido.trim();
        entity.correo = dto.correo.trim().toLowerCase();
        entity.carrera = dto.carrera.trim();
        entity.semestre = dto.semestre;

        this.estudianteRepository.persist(entity);
        return toRepresentation(entity);
    }

    @Transactional
    public Optional<EstudianteRepresentation> actualizar(Long id, EstudianteRepresentation dto) {
        Estudiante entity = this.estudianteRepository.findById(id);
        if (entity == null) {
            return Optional.empty();
        }
        entity.nombre = dto.nombre.trim();
        entity.apellido = dto.apellido.trim();
        entity.correo = dto.correo.trim().toLowerCase();
        entity.carrera = dto.carrera.trim();
        entity.semestre = dto.semestre;
        return Optional.of(toRepresentation(entity));
    }

    @Transactional
    public boolean eliminar(Long id) {
        return this.estudianteRepository.deleteById(id);
    }

    private EstudianteRepresentation toRepresentation(Estudiante est) {
        EstudianteRepresentation dto = new EstudianteRepresentation();
        dto.id = est.id;
        dto.nombre = est.nombre;
        dto.apellido = est.apellido;
        dto.correo = est.correo;
        dto.carrera = est.carrera;
        dto.semestre = est.semestre;
        return dto;
    }
}
