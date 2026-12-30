package ec.edu.uce.matricula.interfaces;

import java.util.List;
import java.util.Optional;

import ec.edu.uce.matricula.application.EstudianteService;
import ec.edu.uce.matricula.application.representation.ApiResponse;
import ec.edu.uce.matricula.application.representation.EstudianteRepresentation;
import ec.edu.uce.matricula.infrastructure.InstanceMetadataProvider;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/estudiantes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EstudianteResource {

    @Inject
    EstudianteService estudianteService;

    @Inject
    InstanceMetadataProvider instanceMetadataProvider;

    @GET
    public Response listarTodos() {
        List<EstudianteRepresentation> estudiantes = this.estudianteService.listarTodos();
        return Response.ok(ApiResponse.ofList(instancia(), estudiantes.size(), estudiantes)).build();
    }

    @GET
    @Path("/{id}")
    public Response consultarPorId(@PathParam("id") Long id) {
        Optional<EstudianteRepresentation> estudiante = this.estudianteService.consultarPorId(id);
        if (estudiante.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.message(instancia(), "Estudiante no encontrado con id: " + id))
                    .build();
        }
        return Response.ok(ApiResponse.of(instancia(), estudiante.get())).build();
    }

    @POST
    public Response crear(EstudianteRepresentation dto) {
        String error = validarCampos(dto);
        if (error != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.message(instancia(), error))
                    .build();
        }

        String correoNormalizado = dto.correo.trim().toLowerCase();
        if (this.estudianteService.existeCorreo(correoNormalizado)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ApiResponse.message(instancia(), "Ya existe un estudiante con el correo: " + correoNormalizado))
                    .build();
        }

        EstudianteRepresentation creado = this.estudianteService.crear(dto);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.of(instancia(), "Estudiante creado correctamente", creado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, EstudianteRepresentation dto) {
        String error = validarCampos(dto);
        if (error != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.message(instancia(), error))
                    .build();
        }

        if (this.estudianteService.consultarPorId(id).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.message(instancia(), "Estudiante no encontrado con id: " + id))
                    .build();
        }

        String correoNormalizado = dto.correo.trim().toLowerCase();
        if (this.estudianteService.existeCorreoEnOtroEstudiante(correoNormalizado, id)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ApiResponse.message(instancia(), "Ya existe otro estudiante con el correo: " + correoNormalizado))
                    .build();
        }

        EstudianteRepresentation actualizado = this.estudianteService.actualizar(id, dto).orElseThrow();
        return Response.ok(ApiResponse.of(instancia(), "Estudiante actualizado correctamente", actualizado)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        boolean eliminado = this.estudianteService.eliminar(id);
        if (!eliminado) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.message(instancia(), "Estudiante no encontrado con id: " + id))
                    .build();
        }
        return Response.ok(ApiResponse.message(instancia(), "Estudiante eliminado correctamente con id: " + id)).build();
    }

    private String validarCampos(EstudianteRepresentation dto) {
        if (dto == null) {
            return "El cuerpo JSON del estudiante es obligatorio";
        }
        if (dto.nombre == null || dto.nombre.isBlank()) {
            return "El campo 'nombre' es obligatorio";
        }
        if (dto.apellido == null || dto.apellido.isBlank()) {
            return "El campo 'apellido' es obligatorio";
        }
        if (dto.correo == null || dto.correo.isBlank() || !dto.correo.contains("@")) {
            return "El campo 'correo' es obligatorio y debe tener formato valido";
        }
        if (dto.carrera == null || dto.carrera.isBlank()) {
            return "El campo 'carrera' es obligatorio";
        }
        if (dto.semestre == null || dto.semestre < 1 || dto.semestre > 12) {
            return "El campo 'semestre' es obligatorio y debe estar entre 1 y 12";
        }
        return null;
    }

    private String instancia() {
        return this.instanceMetadataProvider.getInstanceId();
    }
}
