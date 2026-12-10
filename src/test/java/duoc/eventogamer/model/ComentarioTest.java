package duoc.eventogamer.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ComentarioTest {

    @Test
    @DisplayName("Comentario asigna evento, usuario, contenido y fechaCreacion")
    void constructorYGetters() {
        Evento evento = new Evento();
        Usuario usuario = new Usuario("gina", "hash", Set.of("USER"));

        Comentario comentario = new Comentario(evento, usuario, "¡Excelente torneo!");
        comentario.setId(4L);

        assertEquals(4L, comentario.getId());
        assertSame(evento, comentario.getEvento());
        assertSame(usuario, comentario.getUsuario());
        assertEquals("¡Excelente torneo!", comentario.getContenido());
        assertNotNull(comentario.getFechaCreacion());
    }

    @Test
    @DisplayName("Comentario vacío permite asignar evento, usuario, contenido y fecha con setters")
    void constructorVacioYSetters() {
        Evento evento = new Evento();
        Usuario usuario = new Usuario("gina", "hash", Set.of("USER"));
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 5, 10, 0);
        Comentario comentario = new Comentario();
        comentario.setEvento(evento);
        comentario.setUsuario(usuario);
        comentario.setContenido("Muy entretenido");
        comentario.setFechaCreacion(fecha);

        assertSame(evento, comentario.getEvento());
        assertSame(usuario, comentario.getUsuario());
        assertEquals("Muy entretenido", comentario.getContenido());
        assertEquals(fecha, comentario.getFechaCreacion());
    }
}
