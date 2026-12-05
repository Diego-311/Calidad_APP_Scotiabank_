package PruebaScotiabankJava;

import java.util.List;

public class BloquearTarjetaDefinitivamenteRoboMain {

    static final String TARJETA_AFECTADA = "Cuenta Sueldo Scotia";
    static final String MOTIVO_BLOQUEO = "Robo de tarjeta o dispositivo";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        USER_PROFILE_VIEW,
        CARD_SECURITY_VIEW,
        BLOCK_CARD_THEFT_FORM_VIEW,
        PERMANENT_BLOCK_CONFIRM_VIEW,
        CARD_PERMANENTLY_BLOCKED_VIEW,
        ERROR_VIEW
    }

    static class BloqueoTarjetaDefinitivoService {
        private final List<String> tarjetasDisponibles = List.of(
            "Cuenta Sueldo Scotia",
            "Cuenta Ahorros Soles",
            "Tarjeta Credito Visa"
        );
        private final List<String> motivosPermitidos = List.of(
            "Robo de tarjeta o dispositivo",
            "Extravio o perdida de tarjeta"
        );

        private String tarjetaSeleccionada = "";
        private String motivoSeleccionado = "";
        private boolean confirmacionMarcada = false;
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

        VistaActual seleccionarTarjetaYMotivo(
            VistaActual vistaActual,
            String tarjeta,
            String motivo
        ) {
            boolean tarjetaValida = tarjeta != null && tarjetasDisponibles.contains(tarjeta);
            boolean motivoValido = motivo != null && motivosPermitidos.contains(motivo);

            if (vistaActual == VistaActual.BLOCK_CARD_THEFT_FORM_VIEW && tarjetaValida && motivoValido) {
                this.tarjetaSeleccionada = tarjeta;
                this.motivoSeleccionado = motivo;
                return VistaActual.PERMANENT_BLOCK_CONFIRM_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual marcarConfirmacionBloqueoPermanente(VistaActual vistaActual, boolean confirmado) {
            if (vistaActual == VistaActual.PERMANENT_BLOCK_CONFIRM_VIEW && confirmado) {
                this.confirmacionMarcada = true;
                return VistaActual.PERMANENT_BLOCK_CONFIRM_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual bloquearTarjetaDefinitivamente(VistaActual vistaActual) {
            if (vistaActual == VistaActual.PERMANENT_BLOCK_CONFIRM_VIEW
                && confirmacionMarcada
                && !tarjetaSeleccionada.isEmpty()
                && !motivoSeleccionado.isEmpty()) {
                this.tarjetaBloqueadaDefinitivamente = true;
                return VistaActual.CARD_PERMANENTLY_BLOCKED_VIEW;
            }
            return VistaActual.ERROR_VIEW;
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
        BloqueoTarjetaDefinitivoService service = new BloqueoTarjetaDefinitivoService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.ingresarPerfilUsuarioDesdeHome(v2);
        VistaActual v4 = service.abrirSeguridadDeTarjetas(v3);
        VistaActual v5 = service.pulsarBloquearPorRoboOExtravio(v4);
        VistaActual v6 = service.seleccionarTarjetaYMotivo(v5, TARJETA_AFECTADA, MOTIVO_BLOQUEO);
        VistaActual v7 = service.marcarConfirmacionBloqueoPermanente(v6, true);
        VistaActual v8 = service.bloquearTarjetaDefinitivamente(v7);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Paso 6: " + v6);
        System.out.println("Paso 7: " + v7);
        System.out.println("Paso 8: " + v8);
        System.out.println("Tarjeta afectada: " + service.getTarjetaSeleccionada());
        System.out.println("Motivo: " + service.getMotivoSeleccionado());
        System.out.println("Bloqueada definitivamente: " + service.isTarjetaBloqueadaDefinitivamente());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.USER_PROFILE_VIEW
            || v4 != VistaActual.CARD_SECURITY_VIEW
            || v5 != VistaActual.BLOCK_CARD_THEFT_FORM_VIEW
            || v6 != VistaActual.PERMANENT_BLOCK_CONFIRM_VIEW
            || v7 != VistaActual.PERMANENT_BLOCK_CONFIRM_VIEW
            || v8 != VistaActual.CARD_PERMANENTLY_BLOCKED_VIEW
            || !service.isTarjetaBloqueadaDefinitivamente()) {
            throw new AssertionError("Fallo el Caso 27: bloquear tarjeta definitivamente por robo");
        }

        System.out.println("Caso 27 OK: tarjeta 'Cuenta Sueldo Scotia' bloqueada definitivamente.");
    }
}