package duoc.eventogamer.dto;

import duoc.eventogamer.model.CanalCompartido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompartirEventoRequestTest {

    @Test
    @DisplayName("CompartirEventoRequest almacena canal y mensaje")
    void constructorYGetters() {
        CompartirEventoRequest req = new CompartirEventoRequest(CanalCompartido.TWITTER, "¡Súmate!");
        assertEquals(CanalCompartido.TWITTER, req.getCanal());
        assertEquals("¡Súmate!", req.getMensaje());
    }

    @Test
    @DisplayName("CompartirEventoRequest permite asignar canal y mensaje con setters")
    void constructorVacioYSetters() {
        CompartirEventoRequest req = new CompartirEventoRequest();
        req.setCanal(CanalCompartido.LINKEDIN);
        req.setMensaje("Comparto este evento");

        assertEquals(CanalCompartido.LINKEDIN, req.getCanal());
        assertEquals("Comparto este evento", req.getMensaje());
    }
}
