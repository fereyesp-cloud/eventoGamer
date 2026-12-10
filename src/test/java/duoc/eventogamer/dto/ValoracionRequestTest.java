package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValoracionRequestTest {

    @Test
    @DisplayName("ValoracionRequest almacena la puntuación")
    void constructorYGetters() {
        ValoracionRequest req = new ValoracionRequest(5);
        assertEquals(5, req.getPuntuacion());
    }

    @Test
    @DisplayName("ValoracionRequest permite asignar la puntuación con setter")
    void constructorVacioYSetter() {
        ValoracionRequest req = new ValoracionRequest();
        assertNull(req.getPuntuacion());
        req.setPuntuacion(2);
        assertEquals(2, req.getPuntuacion());
    }
}
