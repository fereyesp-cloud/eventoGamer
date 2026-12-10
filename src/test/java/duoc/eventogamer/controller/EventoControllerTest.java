package duoc.eventogamer.controller;

import duoc.eventogamer.dto.ComentarioRequest;
import duoc.eventogamer.dto.CompartirEventoRequest;
import duoc.eventogamer.dto.EventoCompartidoDTO;
import duoc.eventogamer.dto.EventoMediaRequest;
import duoc.eventogamer.dto.ResumenValoracionesDTO;
import duoc.eventogamer.dto.ValoracionRequest;
import duoc.eventogamer.model.CanalCompartido;
import duoc.eventogamer.model.Evento;
import duoc.eventogamer.model.TipoMedia;
import duoc.eventogamer.service.EventoInteraccionService;
import duoc.eventogamer.service.EventoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventoControllerTest {

    private static final String EXITO = "mensajeExito";
    private static final String ERROR = "mensajeError";
    private static final String REDIRECT_MULTIMEDIA = "redirect:/eventos/1#multimedia";
    private static final String REDIRECT_COMPARTIR = "redirect:/eventos/1#compartir";
    private static final String REDIRECT_COMENTARIOS = "redirect:/eventos/1#comentarios";
    private static final String REDIRECT_VALORACIONES = "redirect:/eventos/1#valoraciones";

    private EventoInteraccionService interaccionService;
    private EventoController controller;
    private Authentication usuario;
    private Authentication admin;
    private RedirectAttributesModelMap redirect;

    @BeforeEach
    void setUp() {
        interaccionService = mock(EventoInteraccionService.class);
        controller = new EventoController(mock(EventoService.class), interaccionService);
        usuario = new UsernamePasswordAuthenticationToken("fernando", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
        admin = new UsernamePasswordAuthenticationToken("admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN")));
        redirect = new RedirectAttributesModelMap();
    }

    private static ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    @Test
    @DisplayName("listar y detalle retornan las vistas eventos y evento-detalle con sus atributos")
    void listarYDetalleEventos() {
        EventoService eventoService = mock(EventoService.class);
        EventoInteraccionService interaccion = mock(EventoInteraccionService.class);
        EventoController eventoController = new EventoController(eventoService, interaccion);

        when(eventoService.buscarAvanzado(any(), any(), any(), any(), any(), any())).thenReturn(List.of());
        when(eventoService.categorias()).thenReturn(List.of("Torneo"));
        when(eventoService.videojuegos()).thenReturn(List.of("Valorant"));
        when(eventoService.modalidades()).thenReturn(List.of("Presencial", "Online"));
        when(eventoService.ubicaciones()).thenReturn(List.of("Santiago"));

        ConcurrentModel modelListado = new ConcurrentModel();
        assertEquals("eventos", eventoController.listar(null, null, null, null, null, null, modelListado));

        Evento evento = new Evento(1L, "Torneo", "Desc", "Valorant", "Torneo", "Chile", "Santiago",
                "Presencial", LocalDate.of(2026, 11, 14), LocalTime.of(10, 0), "Santiago", "Dir", null,
                "Org", List.of(), List.of(), "Req", "Insc", List.of(), "/img/a.jpg",
                true, true, true, false, true, true, LocalDate.of(2026, 10, 20));
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("fernando");
        when(auth.getAuthorities()).thenReturn(List.of());
        when(eventoService.buscarPorId(1L)).thenReturn(Optional.of(evento));
        when(interaccion.listarMedia(1L)).thenReturn(List.of());
        when(interaccion.listarComentarios(1L)).thenReturn(List.of());
        when(interaccion.obtenerResumenValoraciones(1L, "fernando"))
                .thenReturn(new ResumenValoracionesDTO(1L, 5.0, 1L, 5, List.of()));
        when(interaccion.listarCompartidosPorEvento(1L)).thenReturn(List.of());
        when(interaccion.construirEnlacesRedesSociales(evento, null)).thenReturn(Map.of());

        ConcurrentModel modelDetalle = new ConcurrentModel();
        assertEquals("evento-detalle", eventoController.detalle(1L, auth, modelDetalle));
        assertEquals("compartidos", eventoController.muroCompartidos(new ConcurrentModel()));
    }

    @Test
    @DisplayName("agregarMediaUrl muestra mensaje distinto para foto y video")
    void agregarMediaUrlFotoYVideo() {
        assertEquals(REDIRECT_MULTIMEDIA,
                controller.agregarMediaUrl(1L, TipoMedia.FOTO, "https://a.com/a.jpg", "A", usuario, redirect));
        assertEquals("Fotografía agregada al evento.", redirect.getFlashAttributes().get(EXITO));

        RedirectAttributesModelMap redirectVideo = new RedirectAttributesModelMap();
        controller.agregarMediaUrl(1L, TipoMedia.VIDEO, "https://youtu.be/abcdefghijk", null, usuario, redirectVideo);
        assertEquals("Video agregado al evento.", redirectVideo.getFlashAttributes().get(EXITO));

        verify(interaccionService, times(2)).agregarMediaPorUrl(eq(1L), eq("fernando"), any(EventoMediaRequest.class));
    }

    @Test
    @DisplayName("agregarMediaUrl muestra el error del servicio")
    void agregarMediaUrlMuestraError() {
        when(interaccionService.agregarMediaPorUrl(eq(1L), eq("fernando"), any(EventoMediaRequest.class)))
                .thenThrow(error("URL no válida"));

        assertEquals(REDIRECT_MULTIMEDIA,
                controller.agregarMediaUrl(1L, TipoMedia.FOTO, "http://a.com", null, usuario, redirect));
        assertEquals("URL no válida", redirect.getFlashAttributes().get(ERROR));
        assertNull(redirect.getFlashAttributes().get(EXITO));
    }

    @Test
    @DisplayName("subirMediaArchivo informa éxito o error al subir el archivo")
    void subirMediaArchivoExitoYError() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "a.png", "image/png", new byte[]{1});
        MockMultipartFile invalido = new MockMultipartFile("archivo", "a.exe", "application/x-msdownload", new byte[]{1});
        when(interaccionService.subirMediaArchivo(1L, "fernando", TipoMedia.FOTO, invalido, null))
                .thenThrow(error("Formato no permitido"));

        assertEquals(REDIRECT_MULTIMEDIA,
                controller.subirMediaArchivo(1L, TipoMedia.FOTO, archivo, "Foto", usuario, redirect));
        assertEquals("Archivo multimedia subido correctamente.", redirect.getFlashAttributes().get(EXITO));

        RedirectAttributesModelMap redirectError = new RedirectAttributesModelMap();
        controller.subirMediaArchivo(1L, TipoMedia.FOTO, invalido, null, usuario, redirectError);
        assertEquals("Formato no permitido", redirectError.getFlashAttributes().get(ERROR));
    }

    @Test
    @DisplayName("eliminarMedia indica si el usuario es administrador e informa éxito o error")
    void eliminarMediaExitoYError() {
        doThrow(error("Sin permiso")).when(interaccionService).eliminarMedia(1L, 7L, "fernando", false);

        assertEquals(REDIRECT_MULTIMEDIA, controller.eliminarMedia(1L, 7L, admin, redirect));
        assertEquals("Elemento multimedia eliminado.", redirect.getFlashAttributes().get(EXITO));
        verify(interaccionService).eliminarMedia(1L, 7L, "admin", true);

        RedirectAttributesModelMap redirectError = new RedirectAttributesModelMap();
        controller.eliminarMedia(1L, 7L, usuario, redirectError);
        assertEquals("Sin permiso", redirectError.getFlashAttributes().get(ERROR));
    }

    @Test
    @DisplayName("compartirEvento en el sitio web muestra mensaje del muro comunitario")
    void compartirEventoSitioWeb() {
        when(interaccionService.compartirEvento(eq(1L), eq("fernando"), any(CompartirEventoRequest.class)))
                .thenReturn(new EventoCompartidoDTO());

        assertEquals(REDIRECT_COMPARTIR, controller.compartirEvento(1L, CanalCompartido.SITIO_WEB, null, usuario, redirect));
        assertEquals("¡Evento compartido en el muro de la comunidad!", redirect.getFlashAttributes().get(EXITO));
        assertNull(redirect.getFlashAttributes().get("enlaceRedSocial"));
    }

    @Test
    @DisplayName("compartirEvento en red social entrega el enlace y el canal")
    void compartirEventoRedSocial() {
        EventoCompartidoDTO dto = new EventoCompartidoDTO();
        dto.setEnlaceCompartido("https://wa.me/?text=hola");
        when(interaccionService.compartirEvento(eq(1L), eq("fernando"), any(CompartirEventoRequest.class)))
                .thenReturn(dto);

        controller.compartirEvento(1L, CanalCompartido.WHATSAPP, "Hola", usuario, redirect);

        assertEquals("Compartido registrado para WHATSAPP.", redirect.getFlashAttributes().get(EXITO));
        assertEquals("https://wa.me/?text=hola", redirect.getFlashAttributes().get("enlaceRedSocial"));
        assertEquals("WHATSAPP", redirect.getFlashAttributes().get("canalRedSocial"));
    }

    @Test
    @DisplayName("compartirEvento muestra el error del servicio")
    void compartirEventoMuestraError() {
        when(interaccionService.compartirEvento(eq(1L), eq("fernando"), any(CompartirEventoRequest.class)))
                .thenThrow(error("Evento no encontrado"));

        assertEquals(REDIRECT_COMPARTIR, controller.compartirEvento(1L, CanalCompartido.TWITTER, null, usuario, redirect));
        assertEquals("Evento no encontrado", redirect.getFlashAttributes().get(ERROR));
    }

    @Test
    @DisplayName("agregarComentario informa éxito o error al publicar")
    void agregarComentarioExitoYError() {
        when(interaccionService.agregarComentario(eq(1L), eq("gina"), any(ComentarioRequest.class)))
                .thenThrow(error("Comentario muy corto"));
        Authentication gina = new UsernamePasswordAuthenticationToken("gina", null, List.of());

        assertEquals(REDIRECT_COMENTARIOS, controller.agregarComentario(1L, "Buen evento", usuario, redirect));
        assertEquals("Comentario publicado correctamente.", redirect.getFlashAttributes().get(EXITO));

        RedirectAttributesModelMap redirectError = new RedirectAttributesModelMap();
        controller.agregarComentario(1L, "a", gina, redirectError);
        assertEquals("Comentario muy corto", redirectError.getFlashAttributes().get(ERROR));
    }

    @Test
    @DisplayName("eliminarComentario informa éxito o error al eliminar")
    void eliminarComentarioExitoYError() {
        doThrow(error("Sin permiso")).when(interaccionService).eliminarComentario(1L, 9L, "fernando", false);

        assertEquals(REDIRECT_COMENTARIOS, controller.eliminarComentario(1L, 9L, admin, redirect));
        assertEquals("Comentario eliminado.", redirect.getFlashAttributes().get(EXITO));
        verify(interaccionService).eliminarComentario(1L, 9L, "admin", true);

        RedirectAttributesModelMap redirectError = new RedirectAttributesModelMap();
        controller.eliminarComentario(1L, 9L, usuario, redirectError);
        assertEquals("Sin permiso", redirectError.getFlashAttributes().get(ERROR));
    }

    @Test
    @DisplayName("valorarEvento rechaza puntuaciones nulas o fuera del rango 1 a 5 sin llamar al servicio")
    void valorarEventoRechazaPuntuacionInvalida() {
        assertEquals(REDIRECT_VALORACIONES, controller.valorarEvento(1L, null, usuario, redirect));
        assertEquals(REDIRECT_VALORACIONES, controller.valorarEvento(1L, 0, usuario, redirect));
        assertEquals(REDIRECT_VALORACIONES, controller.valorarEvento(1L, 6, usuario, redirect));

        assertEquals("Selecciona una valoración válida entre 1 y 5 estrellas.", redirect.getFlashAttributes().get(ERROR));
        verify(interaccionService, never()).valorarEvento(any(), any(), any());
    }

    @Test
    @DisplayName("valorarEvento guarda la valoración o muestra el error del servicio")
    void valorarEventoExitoYError() {
        when(interaccionService.valorarEvento(eq(1L), eq("gina"), any(ValoracionRequest.class)))
                .thenThrow(error("Evento no encontrado"));
        Authentication gina = new UsernamePasswordAuthenticationToken("gina", null, List.of());

        assertEquals(REDIRECT_VALORACIONES, controller.valorarEvento(1L, 5, usuario, redirect));
        assertEquals("Tu valoración de 5 ★ ha sido guardada.", redirect.getFlashAttributes().get(EXITO));

        RedirectAttributesModelMap redirectError = new RedirectAttributesModelMap();
        controller.valorarEvento(1L, 4, gina, redirectError);
        assertEquals("Evento no encontrado", redirectError.getFlashAttributes().get(ERROR));
    }
}
