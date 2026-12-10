package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ComentarioDTOTest {

    @Test
    @DisplayName("ComentarioDTO almacena id, eventoId, usuario, contenido y fecha")
    void constructorYGetters() {
        LocalDateTime ahora = LocalDateTime.now();
        ComentarioDTO dto = new ComentarioDTO(1L, 2L, "fernando", "Gran evento", ahora);
        assertEquals(1L, dto.getId());
        assertEquals(2L, dto.getEventoId());
        assertEquals("fernando", dto.getUsuario());
        assertEquals("Gran evento", dto.getContenido());
        assertEquals(ahora, dto.getFechaCreacion());
    }

    @Test
    @DisplayName("ComentarioDTO permite asignar sus campos con setters")
    void constructorVacioYSetters() {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 18, 30);
        ComentarioDTO dto = new ComentarioDTO();
        dto.setId(7L);
        dto.setEventoId(3L);
        dto.setUsuario("gina");
        dto.setContenido("Excelente evento");
        dto.setFechaCreacion(fecha);

        assertEquals(7L, dto.getId());
        assertEquals(3L, dto.getEventoId());
        assertEquals("gina", dto.getUsuario());
        assertEquals("Excelente evento", dto.getContenido());
        assertEquals(fecha, dto.getFechaCreacion());
    }
}
