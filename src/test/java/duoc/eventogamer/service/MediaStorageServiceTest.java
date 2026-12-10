package duoc.eventogamer.service;

import duoc.eventogamer.model.TipoMedia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MediaStorageServiceTest {

    @TempDir
    Path tempDir;

    private MediaStorageService servicio;

    @BeforeEach
    void setUp() {
        servicio = new MediaStorageService(tempDir.toString());
    }

    @Test
    @DisplayName("valida URLs HTTPS, guarda archivos permitidos y detecta MIME correctamente")
    void validaUrlYGuardaArchivo() {
        MediaStorageService storage = new MediaStorageService(tempDir.toString());

        assertEquals("https://ejemplo.com/foto.png", storage.validarYNormalizarUrl("https://ejemplo.com/foto.png"));
        assertThrows(ResponseStatusException.class, () -> storage.validarYNormalizarUrl("javascript:alert(1)"));

        MockMultipartFile file = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
        String url = storage.guardarArchivo(file, TipoMedia.FOTO);
        assertTrue(url.startsWith("/uploads/"));
        assertEquals("image/jpeg", storage.detectarMimePorNombre("demo.jpg"));
    }

    private static HttpStatusCode estadoDe(Executable accion) {
        return assertThrows(ResponseStatusException.class, accion).getStatusCode();
    }

    @Test
    @DisplayName("validarYNormalizarUrl acepta rutas internas y rechaza vacías, rutas no permitidas y URLs mal formadas")
    void validarUrlCasosLimite() {
        assertEquals("/img/eventos/valorant-1.jpg", servicio.validarYNormalizarUrl("  /img/eventos/valorant-1.jpg  "));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.validarYNormalizarUrl(null)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.validarYNormalizarUrl("   ")));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.validarYNormalizarUrl("/etc/passwd")));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.validarYNormalizarUrl("https://mal formada.com/a b")));
    }

    @Test
    @DisplayName("guardarArchivo rechaza archivo vacío, demasiado grande o sin tipo")
    void guardarArchivoValidacionesBasicas() {
        MockMultipartFile vacio = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[0]);
        MockMultipartFile valido = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[]{1});
        MultipartFile grande = mock(MultipartFile.class);
        when(grande.isEmpty()).thenReturn(false);
        when(grande.getSize()).thenReturn(8L * 1024 * 1024);

        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.guardarArchivo(null, TipoMedia.FOTO)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.guardarArchivo(vacio, TipoMedia.FOTO)));
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, estadoDe(() -> servicio.guardarArchivo(grande, TipoMedia.FOTO)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.guardarArchivo(valido, null)));
    }

    @Test
    @DisplayName("guardarArchivo valida extensión y tipo MIME de fotos y videos")
    void guardarArchivoValidaExtensionYMime() {
        MockMultipartFile sinExtension = new MockMultipartFile("archivo", "foto", "image/jpeg", new byte[]{1});
        MockMultipartFile extensionVacia = new MockMultipartFile("archivo", "foto.", "image/jpeg", new byte[]{1});
        MockMultipartFile videoMimeFalso = new MockMultipartFile("archivo", "clip.mp4", "image/png", new byte[]{1});
        MockMultipartFile videoSinMime = new MockMultipartFile("archivo", "clip.webm", null, new byte[]{1});
        MockMultipartFile video = new MockMultipartFile("archivo", "clip.MP4", "video/mp4", new byte[]{1, 2});

        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.guardarArchivo(sinExtension, TipoMedia.FOTO)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.guardarArchivo(extensionVacia, TipoMedia.FOTO)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.guardarArchivo(videoMimeFalso, TipoMedia.VIDEO)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.guardarArchivo(videoSinMime, TipoMedia.VIDEO)));
        assertTrue(servicio.guardarArchivo(video, TipoMedia.VIDEO).endsWith(".mp4"));
    }

    @Test
    @DisplayName("guardarArchivo responde 500 si falla la lectura del archivo")
    void guardarArchivoErrorDeLectura() throws IOException {
        MultipartFile roto = mock(MultipartFile.class);
        when(roto.isEmpty()).thenReturn(false);
        when(roto.getSize()).thenReturn(3L);
        when(roto.getOriginalFilename()).thenReturn("foto.png");
        when(roto.getContentType()).thenReturn("image/png");
        when(roto.getInputStream()).thenThrow(new IOException("disco lleno"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, estadoDe(() -> servicio.guardarArchivo(roto, TipoMedia.FOTO)));
    }

    @Test
    @DisplayName("cargarArchivo entrega archivos existentes y rechaza nombres inválidos o inexistentes")
    void cargarArchivoCasos() throws IOException {
        Files.write(tempDir.resolve("existente.png"), new byte[]{1, 2, 3});

        Resource recurso = servicio.cargarArchivo("existente.png");

        assertTrue(recurso.exists());
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.cargarArchivo(null)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> servicio.cargarArchivo("../secreto.png")));
        assertEquals(HttpStatus.NOT_FOUND, estadoDe(() -> servicio.cargarArchivo("noexiste.png")));
    }

    @Test
    @DisplayName("detectarMimePorNombre usa application/octet-stream para extensiones desconocidas")
    void detectarMimeDesconocido() {
        assertEquals("application/octet-stream", servicio.detectarMimePorNombre("notas.txt"));
        assertEquals("video/webm", servicio.detectarMimePorNombre("clip.webm"));
    }

    @Test
    @DisplayName("extraerEmbedUrl genera enlaces embebidos para YouTube y Vimeo")
    void extraerEmbedUrlCasos() {
        assertEquals("https://www.youtube-nocookie.com/embed/abcdefghijk",
                servicio.extraerEmbedUrl("https://www.youtube.com/watch?v=abcdefghijk", TipoMedia.VIDEO));
        assertEquals("https://player.vimeo.com/video/123456",
                servicio.extraerEmbedUrl("https://vimeo.com/123456", TipoMedia.VIDEO));
        assertNull(servicio.extraerEmbedUrl("https://ejemplo.com/video.mp4", TipoMedia.VIDEO));
        assertNull(servicio.extraerEmbedUrl("https://youtu.be/abcdefghijk", TipoMedia.FOTO));
        assertNull(servicio.extraerEmbedUrl(null, TipoMedia.VIDEO));
    }
}
