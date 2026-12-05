package PruebaScotiabankJava;

public class EncenderTarjetaSeguridadMain {

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        CARD_SECURITY_VIEW,
        CARD_TURNED_ON_VIEW,
        ERROR_VIEW
    }

    static class EncendidoTarjetaService {
        private boolean tarjetaEncendida;

        EncendidoTarjetaService(boolean estadoInicialEncendida) {
            this.tarjetaEncendida = estadoInicialEncendida;
        }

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

        VistaActual pulsarActivarEncendidoGeneral(VistaActual vistaActual) {
            if (vistaActual == VistaActual.CARD_SECURITY_VIEW) {
                this.tarjetaEncendida = true;
                return VistaActual.CARD_TURNED_ON_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        boolean isTarjetaEncendida() {
            return tarjetaEncendida;
        }
    }

    public static void main(String[] args) {
        EncendidoTarjetaService service = new EncendidoTarjetaService(false);

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirAjustesDesdeHome(v2);
        VistaActual v4 = service.pulsarActivarEncendidoGeneral(v3);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Tarjeta encendida: " + service.isTarjetaEncendida());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.CARD_SECURITY_VIEW
            || v4 != VistaActual.CARD_TURNED_ON_VIEW
            || !service.isTarjetaEncendida()) {
            throw new AssertionError("Falló el Caso 22: activar Encendido General de Tarjeta");
        }

        System.out.println("Caso 22 OK: tarjeta encendida correctamente desde Encendido General de Tarjeta.");
    }
}