package duoc.eventogamer.controller.api;

import duoc.eventogamer.dto.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ApiExceptionHandlerTest {

    @Test
    @DisplayName("handleResponseStatus y handleMaxSize devuelven JSON limpio con código HTTP correcto")
    void manejaErroresEnJson() {
        ApiExceptionHandler handler = new ApiExceptionHandler();

        ResponseEntity<Map<String, Object>> r404 = handler.handleResponseStatus(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No encontrado"));
        assertEquals(404, r404.getStatusCode().value());
        assertEquals("No encontrado", r404.getBody().get("error"));

        ResponseEntity<Map<String, Object>> r413 = handler.handleMaxSize(
                new MaxUploadSizeExceededException(7L * 1024 * 1024));
        assertEquals(413, r413.getStatusCode().value());
        assertTrue(r413.getBody().get("error").toString().contains("7 MB"));
    }

    @Test
    @DisplayName("handleValidation agrupa los errores por campo conservando el primer mensaje")
    void manejaErroresDeValidacion() throws NoSuchMethodException {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        BeanPropertyBindingResult errores = new BeanPropertyBindingResult(new LoginRequest(), "loginRequest");
        errores.rejectValue("username", "NotBlank", "El nombre de usuario es obligatorio");
        errores.rejectValue("username", "Size", "Segundo mensaje");
        errores.rejectValue("password", "NotBlank", "La contraseña es obligatoria");
        MethodParameter parametro = new MethodParameter(
                LoginRequest.class.getMethod("setUsername", String.class), 0);

        ResponseEntity<Map<String, Object>> respuesta = handler.handleValidation(
                new MethodArgumentNotValidException(parametro, errores));

        assertEquals(400, respuesta.getStatusCode().value());
        Map<String, Object> body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(Map.of("username", "El nombre de usuario es obligatorio",
                "password", "La contraseña es obligatoria"), body.get("campos"));
    }

    @Test
    @DisplayName("handleUnreadable responde 400 y handleResponseStatus usa mensaje genérico sin razón")
    void manejaJsonInvalidoYErrorSinRazon() {
        ApiExceptionHandler handler = new ApiExceptionHandler();

        ResponseEntity<Map<String, Object>> r400 = handler.handleUnreadable(
                new HttpMessageNotReadableException("JSON mal formado", mock(HttpInputMessage.class)));
        ResponseEntity<Map<String, Object>> r409 = handler.handleResponseStatus(
                new ResponseStatusException(HttpStatus.CONFLICT));

        assertEquals(400, r400.getStatusCode().value());
        assertEquals(409, r409.getStatusCode().value());
        Map<String, Object> body = r409.getBody();
        assertNotNull(body);
        assertEquals("Error en la solicitud", body.get("error"));
    }
}
