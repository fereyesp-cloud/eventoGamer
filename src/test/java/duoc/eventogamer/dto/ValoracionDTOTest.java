package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValoracionDTOTest {

    @Test
    @DisplayName("ValoracionDTO almacena puntuación, usuario y fecha")
    void constructorYGetters() {
        LocalDateTime ahora = LocalDateTime.now();
        ValoracionDTO dto = new ValoracionDTO(1L, 2L, "gina", 4, ahora);
        assertEquals(4, dto.getPuntuacion());
        assertEquals("gina", dto.getUsuario());
        assertEquals(ahora, dto.getFechaActualizacion());
    }

    @Test
    @DisplayName("ValoracionDTO permite asignar todos sus campos con setters")
    void constructorVacioYSetters() {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 4, 20, 0);
        ValoracionDTO dto = new ValoracionDTO();
        dto.setId(6L);
        dto.setEventoId(1L);
        dto.setUsuario("admin");
        dto.setPuntuacion(4);
        dto.setFechaActualizacion(fecha);

        assertEquals(6L, dto.getId());
        assertEquals(1L, dto.getEventoId());
        assertEquals("admin", dto.getUsuario());
        assertEquals(4, dto.getPuntuacion());
        assertEquals(fecha, dto.getFechaActualizacion());
    }
}
