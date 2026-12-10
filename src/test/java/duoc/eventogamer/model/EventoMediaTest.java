package duoc.eventogamer.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EventoMediaTest {

    @Test
    @DisplayName("EventoMedia registra tipo, url, título y fechaCreacion")
    void constructorYGetters() {
        Evento evento = new Evento();
        Usuario usuario = new Usuario("fernando", "hash", Set.of("USER"));

        EventoMedia media = new EventoMedia(evento, usuario, TipoMedia.VIDEO,
                "https://www.youtube.com/watch?v=e_E9W2vsRbQ", "Tráiler");
        media.setId(3L);

        assertEquals(3L, media.getId());
        assertEquals(TipoMedia.VIDEO, media.getTipo());
        assertEquals("Tráiler", media.getTitulo());
        assertNotNull(media.getFechaCreacion());
    }

    @Test
    @DisplayName("EventoMedia vacío permite asignar todos sus campos con setters")
    void constructorVacioYSetters() {
        Evento evento = new Evento();
        Usuario usuario = new Usuario("gina", "hash", Set.of("USER"));
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 6, 11, 0);
        EventoMedia media = new EventoMedia();
        media.setEvento(evento);
        media.setUsuario(usuario);
        media.setTipo(TipoMedia.VIDEO);
        media.setUrl("https://youtu.be/abcdefghijk");
        media.setTitulo("Highlights");
        media.setFechaCreacion(fecha);

        assertSame(evento, media.getEvento());
        assertSame(usuario, media.getUsuario());
        assertEquals(TipoMedia.VIDEO, media.getTipo());
        assertEquals("https://youtu.be/abcdefghijk", media.getUrl());
        assertEquals("Highlights", media.getTitulo());
        assertEquals(fecha, media.getFechaCreacion());
    }
}
