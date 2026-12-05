package PruebaScotiabankJava;

import java.util.List;

public class CustomizeHome6AccountsMain {

    static final int MAX_CUENTAS_PERMITIDAS = 6;

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        CUSTOMIZE_HOME_MODAL,
        HOME_PERSONALIZED_VIEW,
        ERROR_VIEW
    }

    static class HomeCustomizationService {
        private List<String> cuentasFijadasEnHome = List.of();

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

        VistaActual abrirPersonalizarHome(VistaActual vistaActual) {
            return vistaActual == VistaActual.HOME_VIEW
                ? VistaActual.CUSTOMIZE_HOME_MODAL
                : VistaActual.ERROR_VIEW;
        }

        VistaActual guardarConfiguracionCuentas(VistaActual vistaActual, List<String> cuentasSeleccionadas) {
            if (vistaActual == VistaActual.CUSTOMIZE_HOME_MODAL
                && cuentasSeleccionadas != null
                && cuentasSeleccionadas.size() == MAX_CUENTAS_PERMITIDAS) {
                this.cuentasFijadasEnHome = List.copyOf(cuentasSeleccionadas);
                return VistaActual.HOME_PERSONALIZED_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        List<String> getCuentasFijadasEnHome() {
            return cuentasFijadasEnHome;
        }
    }

    public static void main(String[] args) {
        HomeCustomizationService service = new HomeCustomizationService();
        List<String> seisCuentas = List.of(
            "Cuenta Ahorros Soles",
            "Cuenta CTS",
            "Cuenta Sueldo",
            "Tarjeta Crédito Visa",
            "Cuenta Dólares",
            "Cuenta Meta Viaje"
        );

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirPersonalizarHome(v2);
        VistaActual v4 = service.guardarConfiguracionCuentas(v3, seisCuentas);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Total cuentas guardadas: " + service.getCuentasFijadasEnHome().size());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.CUSTOMIZE_HOME_MODAL
            || v4 != VistaActual.HOME_PERSONALIZED_VIEW
            || service.getCuentasFijadasEnHome().size() != 6) {
            throw new AssertionError("Falló el Caso 9: personalización del Home con 6 cuentas");
        }

        System.out.println("Caso 9 OK: 6 cuentas seleccionadas y guardadas correctamente.");
    }
}