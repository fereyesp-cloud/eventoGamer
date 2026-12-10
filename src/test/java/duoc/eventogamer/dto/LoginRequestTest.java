package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {

    @Test
    @DisplayName("LoginRequest almacena username y password")
    void constructorYGetters() {
        LoginRequest req = new LoginRequest("fernando", "ClaveDemo");
        assertEquals("fernando", req.getUsername());
        assertEquals("ClaveDemo", req.getPassword());
    }

    @Test
    @DisplayName("LoginRequest permite asignar usuario y contraseña con setters")
    void constructorVacioYSetters() {
        LoginRequest req = new LoginRequest();
        req.setUsername("gina");
        req.setPassword("ClaveDePrueba1");

        assertEquals("gina", req.getUsername());
        assertEquals("ClaveDePrueba1", req.getPassword());
    }
}
