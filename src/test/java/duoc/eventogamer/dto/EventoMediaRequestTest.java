package duoc.eventogamer.dto;

import duoc.eventogamer.model.TipoMedia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventoMediaRequestTest {

    @Test
    @DisplayName("EventoMediaRequest almacena tipo, url y título")
    void constructorYGetters() {
        EventoMediaRequest req = new EventoMediaRequest(TipoMedia.FOTO, "https://cdn.ejemplo.com/a.jpg", "Arena");
        assertEquals(TipoMedia.FOTO, req.getTipo());
        assertEquals("https://cdn.ejemplo.com/a.jpg", req.getUrl());
        assertEquals("Arena", req.getTitulo());
    }

    @Test
    @DisplayName("EventoMediaRequest permite asignar tipo, URL y título con setters")
    void constructorVacioYSetters() {
        EventoMediaRequest req = new EventoMediaRequest();
        req.setTipo(TipoMedia.VIDEO);
        req.setUrl("https://vimeo.com/123456");
        req.setTitulo("Resumen");

        assertEquals(TipoMedia.VIDEO, req.getTipo());
        assertEquals("https://vimeo.com/123456", req.getUrl());
        assertEquals("Resumen", req.getTitulo());
    }
}
