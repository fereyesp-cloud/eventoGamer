package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class EventoResumenDTOTest {

    @Test
    @DisplayName("EventoResumenDTO almacena los campos resumidos del evento")
    void constructorYGetters() {
        EventoResumenDTO dto = new EventoResumenDTO(1L, "Copa LoL", "League of Legends", "Torneo",
                "Chile", "Online", "Online", LocalDate.of(2026, 11, 20), LocalTime.of(18, 0), "/img/lol.jpg", true);
        assertEquals("Copa LoL", dto.getNombre());
        assertEquals("Online", dto.getModalidad());
        assertTrue(dto.isPopular());
    }

    @Test
    @DisplayName("EventoResumenDTO permite asignar todos sus campos con setters")
    void constructorVacioYSetters() {
        LocalDate fecha = LocalDate.of(2026, 12, 15);
        LocalTime hora = LocalTime.of(19, 30);
        EventoResumenDTO dto = new EventoResumenDTO();
        dto.setId(8L);
        dto.setNombre("Copa CS2");
        dto.setVideojuego("Counter-Strike 2");
        dto.setCategoria("Torneo");
        dto.setPais("Chile");
        dto.setCiudad("Concepción");
        dto.setModalidad("Presencial");
        dto.setFecha(fecha);
        dto.setHora(hora);
        dto.setFotoPrincipal("/img/cs2.jpg");
        dto.setPopular(true);

        assertEquals(8L, dto.getId());
        assertEquals("Copa CS2", dto.getNombre());
        assertEquals("Counter-Strike 2", dto.getVideojuego());
        assertEquals("Torneo", dto.getCategoria());
        assertEquals("Chile", dto.getPais());
        assertEquals("Concepción", dto.getCiudad());
        assertEquals("Presencial", dto.getModalidad());
        assertEquals(fecha, dto.getFecha());
        assertEquals(hora, dto.getHora());
        assertEquals("/img/cs2.jpg", dto.getFotoPrincipal());
        assertTrue(dto.isPopular());
    }
}
