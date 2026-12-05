package PruebaScotiabankJava;

import java.util.LinkedHashMap;
import java.util.Map;

public class ShowBalancesHomeMain {

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        ERROR_VIEW
    }

    static class HomeSaldoVisibilidadService {
        private boolean saldosOcultos = true;
        private final Map<String, Double> saldosReales = new LinkedHashMap<>();

        HomeSaldoVisibilidadService() {
            saldosReales.put("Cuenta Ahorros Soles", 2450.50);
            saldosReales.put("Cuenta CTS", 8120.00);
            saldosReales.put("Cuenta Sueldo", 1540.75);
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

        void clickVerSaldos(VistaActual vistaActual) {
            if (vistaActual == VistaActual.HOME_VIEW) {
                this.saldosOcultos = false;
            }
        }

        boolean estanSaldosVisibles() {
            return !saldosOcultos;
        }

        Map<String, String> obtenerSaldosVisiblesEnHome() {
            Map<String, String> visibles = new LinkedHashMap<>();
            for (Map.Entry<String, Double> entry : saldosReales.entrySet()) {
                visibles.put(
                    entry.getKey(),
                    saldosOcultos ? "S/. ******" : "S/. " + entry.getValue()
                );
            }
            return visibles;
        }
    }

    public static void main(String[] args) {
        HomeSaldoVisibilidadService service = new HomeSaldoVisibilidadService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        System.out.println("Saldos antes de pulsar VER: " + service.obtenerSaldosVisiblesEnHome());

        service.clickVerSaldos(v2);
        Map<String, String> saldosDespues = service.obtenerSaldosVisiblesEnHome();

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3 - Saldos visibles: " + service.estanSaldosVisibles());
        System.out.println("Saldos después de pulsar VER: " + saldosDespues);

        boolean algunoSinEnmascarar = saldosDespues.values().stream()
            .noneMatch("S/. ******"::equals);

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || !service.estanSaldosVisibles()
            || !algunoSinEnmascarar) {
            throw new AssertionError("Falló el Caso 12: mostrar saldos en HomeView al pulsar VER");
        }

        System.out.println("Caso 12 OK: saldos visibles correctamente en las cuentas.");
    }
}