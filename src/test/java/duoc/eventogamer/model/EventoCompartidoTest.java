package duoc.eventogamer.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EventoCompartidoTest {

    @Test
    @DisplayName("EventoCompartido almacena canal, mensaje, enlace y fecha")
    void constructorYGetters() {
        Evento evento = new Evento();
        Usuario usuario = new Usuario("fernando", "hash", Set.of("USER"));

        EventoCompartido compartido = new EventoCompartido(
                evento, usuario, CanalCompartido.SITIO_WEB, "¡Participa!", "http://localhost:8080/eventos/1");
        compartido.setId(9L);

        assertEquals(9L, compartido.getId());
        assertEquals(CanalCompartido.SITIO_WEB, compartido.getCanal());
        assertEquals("¡Participa!", compartido.getMensaje());
        assertNotNull(compartido.getFechaCompartido());
    }

    @Test
    @DisplayName("EventoCompartido vacío permite asignar todos sus campos con setters")
    void constructorVacioYSetters() {
        Evento evento = new Evento();
        Usuario usuario = new Usuario("gina", "hash", Set.of("USER"));
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 7, 15, 0);
        EventoCompartido compartido = new EventoCompartido();
        compartido.setEvento(evento);
        compartido.setUsuario(usuario);
        compartido.setCanal(CanalCompartido.TWITTER);
        compartido.setMensaje("Imperdible");
        compartido.setEnlaceCompartido("https://twitter.com/intent/tweet");
        compartido.setFechaCompartido(fecha);

        assertSame(evento, compartido.getEvento());
        assertSame(usuario, compartido.getUsuario());
        assertEquals(CanalCompartido.TWITTER, compartido.getCanal());
        assertEquals("Imperdible", compartido.getMensaje());
        assertEquals("https://twitter.com/intent/tweet", compartido.getEnlaceCompartido());
        assertEquals(fecha, compartido.getFechaCompartido());
    }
}
