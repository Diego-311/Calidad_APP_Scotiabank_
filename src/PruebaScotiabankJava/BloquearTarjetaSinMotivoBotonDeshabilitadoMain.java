package PruebaScotiabankJava;

import java.util.List;

public class BloquearTarjetaSinMotivoBotonDeshabilitadoMain {

    static final String TARJETA_AFECTADA = "Cuenta Sueldo Scotia";
    static final String MOTIVO_REQUERIDO = "Robo de tarjeta o dispositivo";
    static final String MENSAJE_IRREVERSIBILIDAD_ROJO =
        "Debe aceptar la confirmación de irreversibilidad para continuar";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        USER_PROFILE_VIEW,
        CARD_SECURITY_VIEW,
        BLOCK_CARD_THEFT_FORM_VIEW,
        BLOCK_CARD_VALIDATION_ERROR_VIEW,
        ERROR_VIEW
    }

    static class EstadoBotonYValidacionBloqueo {
        final VistaActual vista;
        final boolean botonHabilitado;
        final boolean botonDeshabilitadoPlomo;
        final boolean tarjetaBloqueada;
        final boolean mensajeEnRojoVisible;
        final String mensajeError;

        EstadoBotonYValidacionBloqueo(
            VistaActual vista,
            boolean botonHabilitado,
            boolean botonDeshabilitadoPlomo,
            boolean tarjetaBloqueada,
            boolean mensajeEnRojoVisible,
            String mensajeError
        ) {
            this.vista = vista;
            this.botonHabilitado = botonHabilitado;
            this.botonDeshabilitadoPlomo = botonDeshabilitadoPlomo;
            this.tarjetaBloqueada = tarjetaBloqueada;
            this.mensajeEnRojoVisible = mensajeEnRojoVisible;
            this.mensajeError = mensajeError;
        }
    }

    static class BloqueoTarjetaValidacionService {
        private final List<String> tarjetasDisponibles = List.of(
            "Cuenta Sueldo Scotia",
            "Cuenta Ahorros Soles",
            "Tarjeta Crédito Visa"
        );

        private String tarjetaSeleccionada = "";
        private String motivoSeleccionado = "";
        private boolean confirmacionIrreversibilidadAceptada = false;
        private boolean tarjetaBloqueadaDefinitivamente = false;

        VistaActual abrirClaveDigitalDesdeBiometria(VistaActual vistaActual) {
            return vistaActual == VistaActual.LOGIN_BIOMETRIC_VIEW
                ? VistaActual.DIGITAL_KEY_LOGIN_VIEW
                : vistaActual;
        }

        VistaActual ingresarConClaveDigital(VistaActual vistaActual, String claveDigital) {
            if (vistaActual == VistaActual.DIGITAL_KEY_LOGIN_VIEW && "123456".equals(claveDigital)) {
                return VistaActual.HOME_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual ingresarPerfilUsuarioDesdeHome(VistaActual vistaActual) {
            return vistaActual == VistaActual.HOME_VIEW
                ? VistaActual.USER_PROFILE_VIEW
                : vistaActual;
        }

        VistaActual abrirSeguridadDeTarjetas(VistaActual vistaActual) {
            return vistaActual == VistaActual.USER_PROFILE_VIEW
                ? VistaActual.CARD_SECURITY_VIEW
                : vistaActual;
        }

        VistaActual pulsarBloquearPorRoboOExtravio(VistaActual vistaActual) {
            return vistaActual == VistaActual.CARD_SECURITY_VIEW
                ? VistaActual.BLOCK_CARD_THEFT_FORM_VIEW
                : vistaActual;
        }

        VistaActual seleccionarTarjetaSinMotivo(VistaActual vistaActual, String tarjeta) {
            if (vistaActual == VistaActual.BLOCK_CARD_THEFT_FORM_VIEW
                && tarjeta != null
                && tarjetasDisponibles.contains(tarjeta)) {
                this.tarjetaSeleccionada = tarjeta;
                this.motivoSeleccionado = "";
                return VistaActual.BLOCK_CARD_THEFT_FORM_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        boolean esBotonBloquearDefinitivamenteHabilitado() {
            return !tarjetaSeleccionada.isEmpty()
                && MOTIVO_REQUERIDO.equals(motivoSeleccionado)
                && confirmacionIrreversibilidadAceptada;
        }

        EstadoBotonYValidacionBloqueo intentarPresionarBloquearDefinitivamente(VistaActual vistaActual) {
            if (vistaActual != VistaActual.BLOCK_CARD_THEFT_FORM_VIEW) {
                return new EstadoBotonYValidacionBloqueo(
                    VistaActual.ERROR_VIEW,
                    false,
                    true,
                    false,
                    false,
                    "Vista inválida"
                );
            }

            boolean habilitado = esBotonBloquearDefinitivamenteHabilitado();
            if (!habilitado) {
                this.tarjetaBloqueadaDefinitivamente = false;
                return new EstadoBotonYValidacionBloqueo(
                    VistaActual.BLOCK_CARD_VALIDATION_ERROR_VIEW,
                    false,
                    true,
                    false,
                    true,
                    MENSAJE_IRREVERSIBILIDAD_ROJO
                );
            }

            this.tarjetaBloqueadaDefinitivamente = true;
            return new EstadoBotonYValidacionBloqueo(
                VistaActual.BLOCK_CARD_THEFT_FORM_VIEW,
                true,
                false,
                true,
                false,
                ""
            );
        }

        String getTarjetaSeleccionada() {
            return tarjetaSeleccionada;
        }

        String getMotivoSeleccionado() {
            return motivoSeleccionado;
        }

        boolean isTarjetaBloqueadaDefinitivamente() {
            return tarjetaBloqueadaDefinitivamente;
        }
    }

    public static void main(String[] args) {
        BloqueoTarjetaValidacionService service = new BloqueoTarjetaValidacionService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.ingresarPerfilUsuarioDesdeHome(v2);
        VistaActual v4 = service.abrirSeguridadDeTarjetas(v3);
        VistaActual v5 = service.pulsarBloquearPorRoboOExtravio(v4);
        VistaActual v6 = service.seleccionarTarjetaSinMotivo(v5, TARJETA_AFECTADA);
        EstadoBotonYValidacionBloqueo estado = service.intentarPresionarBloquearDefinitivamente(v6);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Paso 6 - Vista: " + v6 + " | Tarjeta: " + service.getTarjetaSeleccionada()
            + " | Motivo: '" + service.getMotivoSeleccionado() + "'");
        System.out.println("Paso 7 - Vista: " + estado.vista);
        System.out.println("Paso 7 - Botón deshabilitado (plomo): " + estado.botonDeshabilitadoPlomo);
        System.out.println("Paso 7 - Mensaje en rojo visible: " + estado.mensajeEnRojoVisible);
        System.out.println("Paso 7 - Mensaje: " + estado.mensajeError);
        System.out.println("Paso 7 - Tarjeta bloqueada: " + service.isTarjetaBloqueadaDefinitivamente());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.USER_PROFILE_VIEW
            || v4 != VistaActual.CARD_SECURITY_VIEW
            || v5 != VistaActual.BLOCK_CARD_THEFT_FORM_VIEW
            || v6 != VistaActual.BLOCK_CARD_THEFT_FORM_VIEW
            || estado.vista != VistaActual.BLOCK_CARD_VALIDATION_ERROR_VIEW
            || estado.botonHabilitado
            || !estado.botonDeshabilitadoPlomo
            || !estado.mensajeEnRojoVisible
            || !MENSAJE_IRREVERSIBILIDAD_ROJO.equals(estado.mensajeError)
            || service.isTarjetaBloqueadaDefinitivamente()) {
            throw new AssertionError("Falló el Caso 28: bloqueo sin motivo y botón deshabilitado");
        }

        System.out.println("Caso 28 OK: botón en plomo deshabilitado y mensaje en rojo validados correctamente.");
    }
}