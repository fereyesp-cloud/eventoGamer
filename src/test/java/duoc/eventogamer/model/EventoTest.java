package duoc.eventogamer.model;

import duoc.eventogamer.dto.EventoDetalleDTO;
import duoc.eventogamer.dto.EventoResumenDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EventoTest {

    @Test
    @DisplayName("toResumenDTO y toDetalleDTO convierten correctamente la entidad Evento")
    void conversionADtos() {
        Evento evento = new Evento(1L, "Torneo Valorant", "Descripción", "Valorant", "Torneo",
                "Chile", "Santiago", "Presencial", LocalDate.of(2026, 11, 14), LocalTime.of(10, 0),
                "Santiago", "Av. O'Higgins 3349", null, "Gamer Chile", List.of("Gamer Chile"),
                List.of("Caster"), "Req", "Insc", List.of("/img/v1.jpg"), "/img/v1.jpg",
                true, true, true, false, true, true, LocalDate.of(2026, 10, 20));
        Usuario creador = new Usuario("fernando", "hash", Set.of("USER"));
        evento.setCreador(creador);

        EventoResumenDTO resumen = evento.toResumenDTO();
        EventoDetalleDTO detalle = evento.toDetalleDTO();

        assertEquals("Torneo Valorant", resumen.getNombre());
        assertEquals("Av. O'Higgins 3349", detalle.getUbicacion());
        assertEquals(1, detalle.getFotografias().size());
        assertSame(creador, evento.getCreador());
    }

    @Test
    @DisplayName("Evento vacío permite asignar datos generales con setters")
    void settersDatosGenerales() {
        LocalDate fecha = LocalDate.of(2026, 12, 21);
        LocalTime hora = LocalTime.of(18, 0);
        Evento evento = new Evento();
        evento.setId(10L);
        evento.setNombre("Gran Final");
        evento.setDescripcion("Final nacional");
        evento.setVideojuego("Valorant");
        evento.setCategoria("Torneo");
        evento.setPais("Chile");
        evento.setCiudad("Santiago");
        evento.setModalidad("Presencial");
        evento.setFecha(fecha);
        evento.setHora(hora);
        evento.setUbicacion("Movistar Arena");
        evento.setDireccion("Av. Beaucheff 1204");
        evento.setEnlaceAcceso("https://ejemplo.cl/final");

        assertEquals(10L, evento.getId());
        assertEquals("Gran Final", evento.getNombre());
        assertEquals("Final nacional", evento.getDescripcion());
        assertEquals("Valorant", evento.getVideojuego());
        assertEquals("Torneo", evento.getCategoria());
        assertEquals("Chile", evento.getPais());
        assertEquals("Santiago", evento.getCiudad());
        assertEquals("Presencial", evento.getModalidad());
        assertEquals(fecha, evento.getFecha());
        assertEquals(hora, evento.getHora());
        assertEquals("Movistar Arena", evento.getUbicacion());
        assertEquals("Av. Beaucheff 1204", evento.getDireccion());
        assertEquals("https://ejemplo.cl/final", evento.getEnlaceAcceso());
    }

    @Test
    @DisplayName("Evento vacío permite asignar organización, servicios y publicación con setters")
    void settersOrganizacionYServicios() {
        LocalDate publicacion = LocalDate.of(2026, 12, 1);
        Usuario creador = new Usuario("admin", "hash", Set.of("USER", "ADMIN"));
        Evento evento = new Evento();
        evento.setOrganizador("Gamer Chile");
        evento.setOrganizadores(List.of("Gamer Chile", "DUOC"));
        evento.setExpositores(List.of("Caster Pro"));
        evento.setRequisitosParticipacion("Mayor de 16");
        evento.setInformacionInscripcion("Cupos limitados");
        evento.setFotografias(List.of("/img/final.jpg"));
        evento.setFotoPrincipal("/img/final.jpg");
        evento.setEstacionamiento(true);
        evento.setLocomocionColectiva(true);
        evento.setServicioComida(true);
        evento.setAlojamiento(true);
        evento.setDestacado(true);
        evento.setPopular(true);
        evento.setFechaPublicacion(publicacion);
        evento.setCreador(creador);

        assertEquals("Gamer Chile", evento.getOrganizador());
        assertEquals(List.of("Gamer Chile", "DUOC"), evento.getOrganizadores());
        assertEquals(List.of("Caster Pro"), evento.getExpositores());
        assertEquals("Mayor de 16", evento.getRequisitosParticipacion());
        assertEquals("Cupos limitados", evento.getInformacionInscripcion());
        assertEquals(List.of("/img/final.jpg"), evento.getFotografias());
        assertEquals("/img/final.jpg", evento.getFotoPrincipal());
        assertTrue(evento.isEstacionamiento());
        assertTrue(evento.isLocomocionColectiva());
        assertTrue(evento.isServicioComida());
        assertTrue(evento.isAlojamiento());
        assertTrue(evento.isDestacado());
        assertTrue(evento.isPopular());
        assertEquals(publicacion, evento.getFechaPublicacion());
        assertSame(creador, evento.getCreador());
    }
}
