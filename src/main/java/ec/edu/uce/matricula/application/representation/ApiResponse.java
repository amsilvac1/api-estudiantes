package ec.edu.uce.matricula.application.representation;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    public String instancia;
    public String mensaje;
    public Integer total;
    public T data;

    public ApiResponse() {
    }

    public static <T> ApiResponse<T> of(String instancia, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.instancia = instancia;
        response.data = data;
        return response;
    }

    public static <T> ApiResponse<T> of(String instancia, String mensaje, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.instancia = instancia;
        response.mensaje = mensaje;
        response.data = data;
        return response;
    }

    public static <T> ApiResponse<T> ofList(String instancia, int total, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.instancia = instancia;
        response.total = total;
        response.data = data;
        return response;
    }

    public static ApiResponse<Void> message(String instancia, String mensaje) {
        ApiResponse<Void> response = new ApiResponse<>();
        response.instancia = instancia;
        response.mensaje = mensaje;
        return response;
    }
}
