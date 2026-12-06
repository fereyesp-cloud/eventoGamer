package duoc.eventogamer.controller;

import duoc.eventogamer.dto.UsuarioAdminDTO;
import duoc.eventogamer.service.UsuarioAdminService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminUsuarioControllerTest {

    @Test
    @DisplayName("panelUsuarios carga lista y crearUsuario redirige a /admin/usuarios")
    void panelYCreacionDeUsuarios() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        when(service.listarTodos()).thenReturn(List.of(new UsuarioAdminDTO(1L, "admin", true, List.of("ADMIN", "USER"))));

        ConcurrentModel model = new ConcurrentModel();
        assertEquals("admin-usuarios", controller.panelUsuarios(auth, model));
        assertEquals("admin", model.getAttribute("adminActual"));

        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.crearUsuario("nuevo_user", "ClaveSegura2026!", true, redirect));
        verify(service).crearUsuario(any());
    }
        @Test
    @DisplayName("cambiarRolAdmin otorga y quita el rol de administrador con su mensaje")
    void cambiarRolAdminOtorgaYQuita() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");

        RedirectAttributesModelMap otorgar = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.cambiarRolAdmin(2L, true, auth, otorgar));
        assertEquals("Rol de administrador asignado.", otorgar.getFlashAttributes().get("mensajeExito"));
        verify(service).cambiarRolAdmin(2L, true, "admin");

        RedirectAttributesModelMap quitar = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.cambiarRolAdmin(2L, false, auth, quitar));
        assertEquals("Rol de administrador removido.", quitar.getFlashAttributes().get("mensajeExito"));
        verify(service).cambiarRolAdmin(2L, false, "admin");
    }

    @Test
    @DisplayName("cambiarRolAdmin muestra el error cuando el servicio rechaza la operación")
    void cambiarRolAdminMuestraError() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        // Caso de seguridad: un administrador no puede quitarse su propio rol
        doThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes quitarte tu propio rol de administrador."))
                .when(service).cambiarRolAdmin(1L, false, "admin");

        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.cambiarRolAdmin(1L, false, auth, redirect));
        assertEquals("No puedes quitarte tu propio rol de administrador.",
                redirect.getFlashAttributes().get("mensajeError"));
        assertNull(redirect.getFlashAttributes().get("mensajeExito"));
    }

    @Test
    @DisplayName("cambiarEstado activa y desactiva una cuenta con su mensaje")
    void cambiarEstadoActivaYDesactiva() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");

        RedirectAttributesModelMap activar = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.cambiarEstado(2L, true, auth, activar));
        assertEquals("Cuenta activada correctamente.", activar.getFlashAttributes().get("mensajeExito"));
        verify(service).cambiarEstado(2L, true, "admin");

        RedirectAttributesModelMap desactivar = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.cambiarEstado(2L, false, auth, desactivar));
        assertEquals("Cuenta desactivada correctamente.", desactivar.getFlashAttributes().get("mensajeExito"));
        verify(service).cambiarEstado(2L, false, "admin");
    }

    @Test
    @DisplayName("cambiarEstado muestra el error cuando el servicio rechaza la operación")
    void cambiarEstadoMuestraError() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        // Caso de seguridad: un administrador no puede desactivar su propia cuenta
        doThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes desactivar tu propia cuenta."))
                .when(service).cambiarEstado(1L, false, "admin");

        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.cambiarEstado(1L, false, auth, redirect));
        assertEquals("No puedes desactivar tu propia cuenta.", redirect.getFlashAttributes().get("mensajeError"));
        assertNull(redirect.getFlashAttributes().get("mensajeExito"));
    }

    @Test
    @DisplayName("eliminarUsuario elimina la cuenta y muestra el mensaje de éxito")
    void eliminarUsuarioCorrectamente() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");

        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.eliminarUsuario(2L, auth, redirect));
        assertEquals("Usuario eliminado correctamente.", redirect.getFlashAttributes().get("mensajeExito"));
        verify(service).eliminarUsuario(2L, "admin");
    }

    @Test
    @DisplayName("eliminarUsuario muestra el error cuando el servicio rechaza la operación")
    void eliminarUsuarioMuestraError() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin");
        // Caso de seguridad: un administrador no puede eliminarse a sí mismo
        doThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta."))
                .when(service).eliminarUsuario(1L, "admin");

        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.eliminarUsuario(1L, auth, redirect));
        assertEquals("No puedes eliminar tu propia cuenta.", redirect.getFlashAttributes().get("mensajeError"));
        assertNull(redirect.getFlashAttributes().get("mensajeExito"));
    }

    @Test
    @DisplayName("crearUsuario muestra el error cuando el servicio rechaza el usuario")
    void crearUsuarioMuestraError() {
        UsuarioAdminService service = mock(UsuarioAdminService.class);
        AdminUsuarioController controller = new AdminUsuarioController(service);
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe."))
                .when(service).crearUsuario(any());

        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/admin/usuarios", controller.crearUsuario("admin", "ClaveSegura2026!", false, redirect));
        assertEquals("El usuario ya existe.", redirect.getFlashAttributes().get("mensajeError"));
        assertNull(redirect.getFlashAttributes().get("mensajeExito"));
    }
}
