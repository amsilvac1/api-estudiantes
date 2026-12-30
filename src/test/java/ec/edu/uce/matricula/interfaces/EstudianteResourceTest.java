package ec.edu.uce.matricula.interfaces;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.notNullValue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class EstudianteResourceTest {

    @Test
    void testHealthReadyEndpoint() {
        given()
                .when().get("/q/health/ready")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void testCrudCompletoEstudiante() {
        String correoUnico = "juan.perez." + System.currentTimeMillis() + "@uce.edu.ec";

        String nuevoEstudiante = """
                {
                  "nombre": "Juan",
                  "apellido": "Perez",
                  "correo": "%s",
                  "carrera": "Ingenieria en Computacion",
                  "semestre": 6
                }
                """.formatted(correoUnico);

        // 1. POST /estudiantes -> 201 Created
        Integer id = given()
                .contentType(ContentType.JSON)
                .body(nuevoEstudiante)
                .when().post("/estudiantes")
                .then()
                .statusCode(201)
                .header(InstanceHeaderFilter.INSTANCE_HEADER, notNullValue())
                .body("instancia", notNullValue())
                .body("data.id", notNullValue())
                .body("data.nombre", equalTo("Juan"))
                .body("data.apellido", equalTo("Perez"))
                .body("data.correo", equalTo(correoUnico))
                .body("data.carrera", equalTo("Ingenieria en Computacion"))
                .body("data.semestre", equalTo(6))
                .extract().path("data.id");

        // 2. POST duplicado -> 409 Conflict
        given()
                .contentType(ContentType.JSON)
                .body(nuevoEstudiante)
                .when().post("/estudiantes")
                .then()
                .statusCode(409)
                .header(InstanceHeaderFilter.INSTANCE_HEADER, notNullValue())
                .body("instancia", notNullValue());

        // 3. GET /estudiantes -> 200 OK
        given()
                .when().get("/estudiantes")
                .then()
                .statusCode(200)
                .header(InstanceHeaderFilter.INSTANCE_HEADER, notNullValue())
                .body("instancia", notNullValue())
                .body("data.id", hasItem(id));

        // 4. GET /estudiantes/{id} -> 200 OK
        given()
                .when().get("/estudiantes/" + id)
                .then()
                .statusCode(200)
                .header(InstanceHeaderFilter.INSTANCE_HEADER, notNullValue())
                .body("instancia", notNullValue())
                .body("data.id", equalTo(id))
                .body("data.correo", equalTo(correoUnico));

        // 5. PUT /estudiantes/{id} -> 200 OK
        String actualizado = """
                {
                  "nombre": "Juan Carlos",
                  "apellido": "Perez Gomez",
                  "correo": "%s",
                  "carrera": "Ingenieria de Software",
                  "semestre": 7
                }
                """.formatted(correoUnico);

        given()
                .contentType(ContentType.JSON)
                .body(actualizado)
                .when().put("/estudiantes/" + id)
                .then()
                .statusCode(200)
                .header(InstanceHeaderFilter.INSTANCE_HEADER, notNullValue())
                .body("instancia", notNullValue())
                .body("data.nombre", equalTo("Juan Carlos"))
                .body("data.carrera", equalTo("Ingenieria de Software"))
                .body("data.semestre", equalTo(7));

        // 6. DELETE /estudiantes/{id} -> 200 OK
        given()
                .when().delete("/estudiantes/" + id)
                .then()
                .statusCode(200)
                .header(InstanceHeaderFilter.INSTANCE_HEADER, notNullValue())
                .body("instancia", notNullValue());

        // 7. GET /estudiantes/{id} tras eliminar -> 404 Not Found
        given()
                .when().get("/estudiantes/" + id)
                .then()
                .statusCode(404)
                .header(InstanceHeaderFilter.INSTANCE_HEADER, notNullValue())
                .body("instancia", notNullValue());
    }
}
