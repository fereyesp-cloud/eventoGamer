package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventoDetalleDTOTest {

    @Test
    @DisplayName("EventoDetalleDTO expone información completa del evento y métricas sociales")
    void constructorYSetters() {
        EventoDetalleDTO dto = new EventoDetalleDTO(
                1L, "Torneo", "Desc", "Valorant", "Torneo", "Chile", "Santiago", "Presencial",
                LocalDate.of(2026, 11, 14), LocalTime.of(10, 0), "Santiago", null, "Org",
                "Req", "Insc", List.of("/img/a.jpg"), true);
        dto.setPublicadoPor("fernando");
        dto.setPromedioValoracion(4.8);
        dto.setTotalValoraciones(5L);
        dto.setTotalComentarios(3L);
        dto.setTotalCompartidos(2L);

        assertEquals("fernando", dto.getPublicadoPor());
        assertEquals(4.8, dto.getPromedioValoracion());
        assertEquals(5L, dto.getTotalValoraciones());
        assertTrue(dto.isPopular());
    }

    @Test
    @DisplayName("EventoDetalleDTO permite asignar los datos del evento con setters")
    void constructorVacioYSetters() {
        LocalDate fecha = LocalDate.of(2026, 12, 20);
        LocalTime hora = LocalTime.of(16, 0);
        List<String> fotos = List.of("/img/b.jpg");
        List<EventoMediaDTO> multimedia = List.of(new EventoMediaDTO());
        EventoDetalleDTO dto = new EventoDetalleDTO();
        dto.setId(9L);
        dto.setNombre("Liga Fortnite");
        dto.setDescripcion("Torneo online");
        dto.setVideojuego("Fortnite");
        dto.setCategoria("Liga");
        dto.setPais("Chile");
        dto.setCiudad("Valparaíso");
        dto.setModalidad("Online");
        dto.setFecha(fecha);
        dto.setHora(hora);
        dto.setUbicacion("Discord");
        dto.setEnlaceAcceso("https://discord.gg/ejemplo");
        dto.setOrganizador("Org Gamer");
        dto.setRequisitosParticipacion("Cuenta Epic");
        dto.setInformacionInscripcion("Inscripción gratuita");
        dto.setFotografias(fotos);
        dto.setPopular(true);
        dto.setMultimedia(multimedia);

        assertEquals(9L, dto.getId());
        assertEquals("Liga Fortnite", dto.getNombre());
        assertEquals("Torneo online", dto.getDescripcion());
        assertEquals("Fortnite", dto.getVideojuego());
        assertEquals("Liga", dto.getCategoria());
        assertEquals("Chile", dto.getPais());
        assertEquals("Valparaíso", dto.getCiudad());
        assertEquals("Online", dto.getModalidad());
        assertEquals(fecha, dto.getFecha());
        assertEquals(hora, dto.getHora());
        assertEquals("Discord", dto.getUbicacion());
        assertEquals("https://discord.gg/ejemplo", dto.getEnlaceAcceso());
        assertEquals("Org Gamer", dto.getOrganizador());
        assertEquals("Cuenta Epic", dto.getRequisitosParticipacion());
        assertEquals("Inscripción gratuita", dto.getInformacionInscripcion());
        assertEquals(fotos, dto.getFotografias());
        assertTrue(dto.isPopular());
        assertEquals(multimedia, dto.getMultimedia());
    }
}
