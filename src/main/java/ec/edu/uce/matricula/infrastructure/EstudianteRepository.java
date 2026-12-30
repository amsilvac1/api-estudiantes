package ec.edu.uce.matricula.infrastructure;

import java.util.Optional;

import ec.edu.uce.matricula.domain.Estudiante;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EstudianteRepository implements PanacheRepository<Estudiante> {

    public Optional<Estudiante> findByCorreo(String correo) {
        return find("correo", correo).firstResultOptional();
    }
}
