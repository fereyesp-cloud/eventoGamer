package duoc.eventogamer.dto;

import duoc.eventogamer.model.TipoMedia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventoMediaDTOTest {

    @Test
    @DisplayName("EventoMediaDTO guarda tipo, url, embedUrl y autor")
    void constructorYGetters() {
        LocalDateTime ahora = LocalDateTime.now();
        EventoMediaDTO dto = new EventoMediaDTO(1L, 2L, "gina", TipoMedia.VIDEO,
                "https://youtu.be/e_E9W2vsRbQ", "https://www.youtube-nocookie.com/embed/e_E9W2vsRbQ", "Clip", ahora);

        assertEquals(TipoMedia.VIDEO, dto.getTipo());
        assertEquals("gina", dto.getUsuario());
        assertEquals("https://www.youtube-nocookie.com/embed/e_E9W2vsRbQ", dto.getEmbedUrl());
    }

    @Test
    @DisplayName("EventoMediaDTO permite asignar todos sus campos con setters")
    void constructorVacioYSetters() {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 3, 9, 15);
        EventoMediaDTO dto = new EventoMediaDTO();
        dto.setId(4L);
        dto.setEventoId(1L);
        dto.setUsuario("gina");
        dto.setTipo(TipoMedia.VIDEO);
        dto.setUrl("https://youtu.be/abcdefghijk");
        dto.setEmbedUrl("https://www.youtube-nocookie.com/embed/abcdefghijk");
        dto.setTitulo("Final");
        dto.setFechaCreacion(fecha);

        assertEquals(4L, dto.getId());
        assertEquals(1L, dto.getEventoId());
        assertEquals("gina", dto.getUsuario());
        assertEquals(TipoMedia.VIDEO, dto.getTipo());
        assertEquals("https://youtu.be/abcdefghijk", dto.getUrl());
        assertEquals("https://www.youtube-nocookie.com/embed/abcdefghijk", dto.getEmbedUrl());
        assertEquals("Final", dto.getTitulo());
        assertEquals(fecha, dto.getFechaCreacion());
    }
}
