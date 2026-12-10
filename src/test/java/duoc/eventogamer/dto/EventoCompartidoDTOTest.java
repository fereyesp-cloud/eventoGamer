package duoc.eventogamer.dto;

import duoc.eventogamer.model.CanalCompartido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EventoCompartidoDTOTest {

    @Test
    @DisplayName("EventoCompartidoDTO contiene datos del compartido y enlaces sociales")
    void constructorYGetters() {
        LocalDateTime ahora = LocalDateTime.now();
        EventoCompartidoDTO dto = new EventoCompartidoDTO(
                1L, 2L, "Torneo Valorant", "Valorant", "fernando", CanalCompartido.SITIO_WEB,
                "¡Vamos!", "http://localhost:8080/eventos/2", ahora, Map.of("whatsapp", "https://wa.me/?text=hola"));

        assertEquals("Torneo Valorant", dto.getEventoNombre());
        assertEquals(CanalCompartido.SITIO_WEB, dto.getCanal());
        assertEquals("https://wa.me/?text=hola", dto.getEnlacesRedesSociales().get("whatsapp"));
    }

    @Test
    @DisplayName("EventoCompartidoDTO permite asignar todos sus campos con setters")
    void constructorVacioYSetters() {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 2, 12, 0);
        Map<String, String> enlaces = Map.of("facebook", "https://www.facebook.com/sharer");
        EventoCompartidoDTO dto = new EventoCompartidoDTO();
        dto.setId(5L);
        dto.setEventoId(2L);
        dto.setEventoNombre("Copa LoL");
        dto.setEventoVideojuego("League of Legends");
        dto.setUsuario("fernando");
        dto.setCanal(CanalCompartido.FACEBOOK);
        dto.setMensaje("Vamos");
        dto.setEnlaceCompartido("https://www.facebook.com/sharer");
        dto.setFechaCompartido(fecha);
        dto.setEnlacesRedesSociales(enlaces);

        assertEquals(5L, dto.getId());
        assertEquals(2L, dto.getEventoId());
        assertEquals("Copa LoL", dto.getEventoNombre());
        assertEquals("League of Legends", dto.getEventoVideojuego());
        assertEquals("fernando", dto.getUsuario());
        assertEquals(CanalCompartido.FACEBOOK, dto.getCanal());
        assertEquals("Vamos", dto.getMensaje());
        assertEquals("https://www.facebook.com/sharer", dto.getEnlaceCompartido());
        assertEquals(fecha, dto.getFechaCompartido());
        assertEquals(enlaces, dto.getEnlacesRedesSociales());
    }
}
