package controllers;

import dao.EmpleadoDAO;
import dao.UsuarioDAO;
import dao.impl.EmpleadoDAOImpl;
import dao.impl.UsuarioDAOImpl;
import models.EmpleadoModel;
import services.DatabaseConnector;
import models.UsuarioModel;
import utils.NegocioException;
import utils.Validador;

public class LoginController {
    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAOImpl();

    /**
     * Valida el ingreso (credenciales, cuenta activa, empleado asociado y ACTIVO, rol válido).
     * Es la única implementación de la regla de login: la usan la UI gráfica (que muestra el mensaje
     * de la excepción) y la consola (iniciarSesion).
     */
    public EmpleadoModel autenticar(String usuario, String contrasena) throws NegocioException {
        if (!Validador.noVacio(usuario) || contrasena == null || contrasena.isEmpty()) {
            throw new NegocioException("Ingresa tu usuario y tu contraseña.");
        }

        UsuarioModel cuenta = usuarioDAO.autenticar(usuario.trim(), contrasena);
        if (cuenta == null) {
            throw new NegocioException("Usuario o contraseña incorrectos.");
        }
        if (!Validador.esActivo(cuenta.getActivo())) {
            throw new NegocioException("Tu cuenta está inactiva. Contacta con el administrador.");
        }

        EmpleadoModel empleado = empleadoDAO.buscarPorIdUsuario(cuenta.getIdUsuario());
        if (empleado == null) {
            throw new NegocioException("Esta cuenta no está asociada a ningún empleado.");
        }
        if (!Validador.estaEn(empleado.getEstado(), Validador.ACTIVO)) {
            String motivo = Validador.noVacio(empleado.getMotivo()) ? " Motivo: " + empleado.getMotivo() + "." : "";
            throw new NegocioException("Tu estado es " + empleado.getEstado() + ": no puedes ingresar." + motivo);
        }
        if (!Validador.estaEn(empleado.getTipo(), Validador.TIPOS_EMPLEADO)) {
            throw new NegocioException("Tu rol (" + empleado.getTipo() + ") no es válido para ingresar.");
        }
        return empleado;
    }

    /** Versión de consola: imprime el motivo y devuelve null si no puede ingresar. */
    public EmpleadoModel iniciarSesion(String usuario, String contrasena) {
        try {
            return autenticar(usuario, contrasena);
        } catch (NegocioException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    /** Para la pantalla de ingreso: indica si hay conexión con la base de datos (la vista no accede a la infraestructura). */
    public boolean baseDeDatosDisponible() {
        return DatabaseConnector.probarConexion();
    }
}
