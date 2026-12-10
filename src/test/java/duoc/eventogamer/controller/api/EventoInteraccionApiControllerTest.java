package duoc.eventogamer.controller.api;

import duoc.eventogamer.dto.*;
import duoc.eventogamer.model.CanalCompartido;
import duoc.eventogamer.model.TipoMedia;
import duoc.eventogamer.service.EventoInteraccionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EventoInteraccionApiControllerTest {

    @Test
    @DisplayName("expone endpoints privados de media, compartir, comentarios y valoraciones")
    void endpointsDeInteraccionRespondenCorrectamente() {
        EventoInteraccionService service = mock(EventoInteraccionService.class);
        EventoInteraccionApiController controller = new EventoInteraccionApiController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("fernando");
        when(auth.getAuthorities()).thenReturn(List.of());

        when(service.agregarMediaPorUrl(eq(1L), eq("fernando"), any())).thenReturn(new EventoMediaDTO());
        when(service.compartirEvento(eq(1L), eq("fernando"), any())).thenReturn(new EventoCompartidoDTO());
        when(service.agregarComentario(eq(1L), eq("fernando"), any())).thenReturn(new ComentarioDTO());
        when(service.valorarEvento(eq(1L), eq("fernando"), any())).thenReturn(new ResumenValoracionesDTO());

        assertEquals(201, controller.agregarMediaPorUrl(1L, new EventoMediaRequest(TipoMedia.FOTO, "https://a.com/a.jpg", "A"), auth).getStatusCode().value());
        assertEquals(201, controller.compartirEvento(1L, new CompartirEventoRequest(CanalCompartido.SITIO_WEB, "Hola"), auth).getStatusCode().value());
        assertEquals(201, controller.agregarComentario(1L, new ComentarioRequest("Buen evento"), auth).getStatusCode().value());
        assertEquals(201, controller.valorarEvento(1L, new ValoracionRequest(5), auth).getStatusCode().value());
        assertEquals(204, controller.eliminarComentario(1L, 10L, auth).getStatusCode().value());
    }

    @Test
    @DisplayName("endpoints de consulta devuelven 200 con la información del servicio")
    void endpointsDeConsultaRespondenOk() {
        EventoInteraccionService service = mock(EventoInteraccionService.class);
        EventoInteraccionApiController controller = new EventoInteraccionApiController(service);
        Authentication auth = new UsernamePasswordAuthenticationToken("gina", null, List.of());
        List<EventoMediaDTO> media = List.of(new EventoMediaDTO());
        List<EventoCompartidoDTO> compartidos = List.of(new EventoCompartidoDTO());
        List<ComentarioDTO> comentarios = List.of(new ComentarioDTO());
        ResumenValoracionesDTO resumen = new ResumenValoracionesDTO();
        when(service.listarMedia(1L)).thenReturn(media);
        when(service.listarCompartidosEnSitioWeb()).thenReturn(compartidos);
        when(service.listarCompartidosPorEvento(1L)).thenReturn(compartidos);
        when(service.listarComentarios(1L)).thenReturn(comentarios);
        when(service.obtenerResumenValoraciones(1L, "gina")).thenReturn(resumen);

        assertEquals(media, controller.listarMedia(1L).getBody());
        assertEquals(compartidos, controller.listarCompartidosSitioWeb().getBody());
        assertEquals(compartidos, controller.listarCompartidosEvento(1L).getBody());
        assertEquals(comentarios, controller.listarComentarios(1L).getBody());
        assertEquals(resumen, controller.obtenerValoraciones(1L, auth).getBody());
    }

    @Test
    @DisplayName("subirMediaArchivo responde 201 y eliminarMedia indica si el usuario es administrador")
    void subirYEliminarMedia() {
        EventoInteraccionService service = mock(EventoInteraccionService.class);
        EventoInteraccionApiController controller = new EventoInteraccionApiController(service);
        Authentication admin = new UsernamePasswordAuthenticationToken("admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        MockMultipartFile archivo = new MockMultipartFile("archivo", "a.png", "image/png", new byte[]{1});
        EventoMediaDTO creado = new EventoMediaDTO();
        when(service.subirMediaArchivo(1L, "admin", TipoMedia.FOTO, archivo, "Titulo")).thenReturn(creado);

        assertEquals(201, controller.subirMediaArchivo(1L, TipoMedia.FOTO, archivo, "Titulo", admin).getStatusCode().value());
        assertEquals(204, controller.eliminarMedia(1L, 3L, admin).getStatusCode().value());
        verify(service).eliminarMedia(1L, 3L, "admin", true);
    }
}
