package PruebaScotiabankJava;

public class ApagarTarjetaSeguridadMain {

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        CARD_SECURITY_VIEW,
        CARD_TURN_OFF_CONFIRM_MODAL,
        CARD_TURNED_OFF_VIEW,
        ERROR_VIEW
    }

    static class TarjetaSeguridadService {
        private boolean tarjetaEncendida = true;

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

        VistaActual abrirAjustesDesdeHome(VistaActual vistaActual) {
            return vistaActual == VistaActual.HOME_VIEW
                ? VistaActual.CARD_SECURITY_VIEW
                : vistaActual;
        }

        VistaActual pulsarDesactivarEncendidoGeneral(VistaActual vistaActual) {
            if (vistaActual == VistaActual.CARD_SECURITY_VIEW && tarjetaEncendida) {
                return VistaActual.CARD_TURN_OFF_CONFIRM_MODAL;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual confirmarSiApagarTarjeta(VistaActual vistaActual) {
            if (vistaActual == VistaActual.CARD_TURN_OFF_CONFIRM_MODAL) {
                this.tarjetaEncendida = false;
                return VistaActual.CARD_TURNED_OFF_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        boolean isTarjetaEncendida() {
            return tarjetaEncendida;
        }
    }

    public static void main(String[] args) {
        TarjetaSeguridadService service = new TarjetaSeguridadService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirAjustesDesdeHome(v2);
        VistaActual v4 = service.pulsarDesactivarEncendidoGeneral(v3);
        VistaActual v5 = service.confirmarSiApagarTarjeta(v4);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Tarjeta encendida: " + service.isTarjetaEncendida());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.CARD_SECURITY_VIEW
            || v4 != VistaActual.CARD_TURN_OFF_CONFIRM_MODAL
            || v5 != VistaActual.CARD_TURNED_OFF_VIEW
            || service.isTarjetaEncendida()) {
            throw new AssertionError("Falló el Caso 21: apagar tarjeta en Encendido General de Tarjeta");
        }

        System.out.println("Caso 21 OK: tarjeta apagada correctamente tras confirmar 'Sí, apagar tarjeta'.");
    }
}