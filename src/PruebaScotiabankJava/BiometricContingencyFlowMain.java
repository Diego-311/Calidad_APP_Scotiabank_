package PruebaScotiabankJava;
class BiometricContingencyFlowMain {

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        BIO_ERROR_CONTINGENCY_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        ERROR_VIEW
    }

    static class ContingenciaAuthService {
        VistaActual abrirContingenciaPorFalloBiometrico(boolean sensorSinRespuestaOFallo) {
            return sensorSinRespuestaOFallo
                ? VistaActual.BIO_ERROR_CONTINGENCY_VIEW
                : VistaActual.LOGIN_BIOMETRIC_VIEW;
        }

        VistaActual seleccionarUsarClaveDigital(VistaActual vistaActual) {
            return vistaActual == VistaActual.BIO_ERROR_CONTINGENCY_VIEW
                ? VistaActual.DIGITAL_KEY_LOGIN_VIEW
                : vistaActual;
        }

        VistaActual ingresarConClaveDigital(String claveDigital) {
            if ("123456".equals(claveDigital)) {
                return VistaActual.HOME_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }
    }

    public static void main(String[] args) {
        ContingenciaAuthService service = new ContingenciaAuthService();

        VistaActual v1 = service.abrirContingenciaPorFalloBiometrico(true);
        VistaActual v2 = service.seleccionarUsarClaveDigital(v1);
        VistaActual v3 = service.ingresarConClaveDigital("123456");

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);

        if (v1 != VistaActual.BIO_ERROR_CONTINGENCY_VIEW
            || v2 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v3 != VistaActual.HOME_VIEW) {
            throw new AssertionError("Falló el flujo de contingencia biométrica con clave 123456");
        }

        System.out.println("Prueba OK: flujo completado correctamente.");
    }
}