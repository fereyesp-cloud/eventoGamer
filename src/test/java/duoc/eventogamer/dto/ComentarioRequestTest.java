package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComentarioRequestTest {

    @Test
    @DisplayName("ComentarioRequest guarda y devuelve contenido")
    void constructorYGetters() {
        ComentarioRequest req = new ComentarioRequest("Nos vemos en la final");
        assertEquals("Nos vemos en la final", req.getContenido());
    }

    @Test
    @DisplayName("ComentarioRequest permite asignar el contenido con setter")
    void constructorVacioYSetter() {
        ComentarioRequest req = new ComentarioRequest();
        assertNull(req.getContenido());
        req.setContenido("Nos vemos en el torneo");
        assertEquals("Nos vemos en el torneo", req.getContenido());
    }
}
