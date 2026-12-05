package PruebaScotiabankJava;

import java.util.List;
import java.util.Locale;

public class LimiteMaximoDiarioTransferencia3000Main {

    static final double LIMITE_SELECCIONADO = 3000.00;
    static final List<Double> OPCIONES_LIMITE_DIARIO = List.of(1000.00, 3000.00, 5000.00, 10000.00);

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        USER_PROFILE_VIEW,
        TRANSFER_LIMITS_VIEW,
        MODIFY_DAILY_LIMIT_VIEW,
        LIMITS_SAVED_VIEW,
        ERROR_VIEW
    }

    static class LimitesTransferenciaService {
        private double limiteMaximoDiarioActual = 1000.00;
        private double limiteMaximoDiarioSeleccionado = limiteMaximoDiarioActual;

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

        VistaActual abrirLimitesDeTransferencia(VistaActual vistaActual) {
            return vistaActual == VistaActual.USER_PROFILE_VIEW
                ? VistaActual.TRANSFER_LIMITS_VIEW
                : vistaActual;
        }

        VistaActual abrirModificarLimiteMaximoDiario(VistaActual vistaActual) {
            return vistaActual == VistaActual.TRANSFER_LIMITS_VIEW
                ? VistaActual.MODIFY_DAILY_LIMIT_VIEW
                : vistaActual;
        }

        VistaActual seleccionarLimiteMaximoDiario(VistaActual vistaActual, double montoLimite) {
            if (vistaActual == VistaActual.MODIFY_DAILY_LIMIT_VIEW
                && OPCIONES_LIMITE_DIARIO.contains(montoLimite)) {
                this.limiteMaximoDiarioSeleccionado = montoLimite;
                return VistaActual.MODIFY_DAILY_LIMIT_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual guardarLimites(VistaActual vistaActual) {
            if (vistaActual == VistaActual.MODIFY_DAILY_LIMIT_VIEW
                && OPCIONES_LIMITE_DIARIO.contains(limiteMaximoDiarioSeleccionado)) {
                this.limiteMaximoDiarioActual = limiteMaximoDiarioSeleccionado;
                return VistaActual.LIMITS_SAVED_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        double getLimiteMaximoDiarioActual() {
            return limiteMaximoDiarioActual;
        }
    }

    public static void main(String[] args) {
        LimitesTransferenciaService service = new LimitesTransferenciaService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.ingresarPerfilUsuarioDesdeHome(v2);
        VistaActual v4 = service.abrirLimitesDeTransferencia(v3);
        VistaActual v5 = service.abrirModificarLimiteMaximoDiario(v4);
        VistaActual v6 = service.seleccionarLimiteMaximoDiario(v5, LIMITE_SELECCIONADO);
        VistaActual v7 = service.guardarLimites(v6);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Paso 6: " + v6);
        System.out.println("Paso 7: " + v7);
        System.out.printf(
            Locale.US,
            "Límite máximo diario guardado: S/ %.2f%n",
            service.getLimiteMaximoDiarioActual()
        );

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.USER_PROFILE_VIEW
            || v4 != VistaActual.TRANSFER_LIMITS_VIEW
            || v5 != VistaActual.MODIFY_DAILY_LIMIT_VIEW
            || v6 != VistaActual.MODIFY_DAILY_LIMIT_VIEW
            || v7 != VistaActual.LIMITS_SAVED_VIEW
            || Double.compare(service.getLimiteMaximoDiarioActual(), LIMITE_SELECCIONADO) != 0) {
            throw new AssertionError("Falló el Caso 25: guardar límite máximo diario de 3000 soles");
        }

        System.out.println("Caso 25 OK: límite máximo diario de 3000 soles guardado correctamente.");
    }
}