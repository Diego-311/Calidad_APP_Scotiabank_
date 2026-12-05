package PruebaScotiabankJava;

public class DigitalKeyDirectLoginMain {

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        ERROR_VIEW
    }

    static class AccesoClaveDigitalService {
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
    }

    public static void main(String[] args) {
        AccesoClaveDigitalService service = new AccesoClaveDigitalService();

        VistaActual inicio = VistaActual.LOGIN_BIOMETRIC_VIEW;
        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(inicio);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW || v2 != VistaActual.HOME_VIEW) {
            throw new AssertionError("Falló el Caso 2: ingreso directo con Clave Digital 123456");
        }

        System.out.println("Caso 2 OK: acceso con Clave Digital completado correctamente.");
    }
}