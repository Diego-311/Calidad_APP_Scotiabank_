package PruebaScotiabankJava;

import java.util.Locale;

public class LimiteMaximoDiarioExcedido15000Main {

    static final double MONTO_EXCEDIDO = 15000.00;
    static final double LIMITE_MAXIMO_BANCA_MOVIL = 10000.00;
    static final String MENSAJE_EXCESO_LIMITE =
        "El monto ingresado supera el límite máximo permitido en la banca móvil (S/ 10,000.00)";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        USER_PROFILE_VIEW,
        TRANSFER_LIMITS_VIEW,
        MODIFY_DAILY_LIMIT_VIEW,
        MODIFY_DAILY_LIMIT_ERROR_VIEW,
        ERROR_VIEW
    }

    static class ResultadoValidacionLimite {
        final VistaActual vista;
        final boolean guardadoExitoso;
        final boolean campoResaltadoRojo;
        final String mensajeError;

        ResultadoValidacionLimite(
            VistaActual vista,
            boolean guardadoExitoso,
            boolean campoResaltadoRojo,
            String mensajeError
        ) {
            this.vista = vista;
            this.guardadoExitoso = guardadoExitoso;
            this.campoResaltadoRojo = campoResaltadoRojo;
            this.mensajeError = mensajeError;
        }
    }

    static class LimiteMaximoValidacionService {
        private double limiteMaximoDiarioActual = 3000.00;
        private double montoIngresadoEnCampo;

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

        VistaActual seleccionarMontoLimiteDiario(VistaActual vistaActual, double monto) {
            if (vistaActual == VistaActual.MODIFY_DAILY_LIMIT_VIEW) {
                this.montoIngresadoEnCampo = monto;
                return VistaActual.MODIFY_DAILY_LIMIT_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        ResultadoValidacionLimite guardarLimites(VistaActual vistaActual) {
            if (vistaActual != VistaActual.MODIFY_DAILY_LIMIT_VIEW) {
                return new ResultadoValidacionLimite(
                    VistaActual.ERROR_VIEW,
                    false,
                    false,
                    "Vista inválida"
                );
            }

            if (montoIngresadoEnCampo > LIMITE_MAXIMO_BANCA_MOVIL) {
                return new ResultadoValidacionLimite(
                    VistaActual.MODIFY_DAILY_LIMIT_ERROR_VIEW,
                    false,
                    true,
                    MENSAJE_EXCESO_LIMITE
                );
            }

            this.limiteMaximoDiarioActual = montoIngresadoEnCampo;
            return new ResultadoValidacionLimite(
                VistaActual.MODIFY_DAILY_LIMIT_VIEW,
                true,
                false,
                ""
            );
        }

        double getLimiteMaximoDiarioActual() {
            return limiteMaximoDiarioActual;
        }
    }

    public static void main(String[] args) {
        LimiteMaximoValidacionService service = new LimiteMaximoValidacionService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.ingresarPerfilUsuarioDesdeHome(v2);
        VistaActual v4 = service.abrirLimitesDeTransferencia(v3);
        VistaActual v5 = service.abrirModificarLimiteMaximoDiario(v4);
        VistaActual v6 = service.seleccionarMontoLimiteDiario(v5, MONTO_EXCEDIDO);
        ResultadoValidacionLimite res = service.guardarLimites(v6);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Paso 6: " + v6);
        System.out.println("Paso 7 - Vista: " + res.vista);
        System.out.println("Paso 7 - Guardado exitoso: " + res.guardadoExitoso);
        System.out.println("Paso 7 - Campo resaltado en rojo: " + res.campoResaltadoRojo);
        System.out.println("Paso 7 - Mensaje: " + res.mensajeError);
        System.out.printf(
            Locale.US,
            "Límite diario sin cambios: S/ %.2f%n",
            service.getLimiteMaximoDiarioActual()
        );

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.USER_PROFILE_VIEW
            || v4 != VistaActual.TRANSFER_LIMITS_VIEW
            || v5 != VistaActual.MODIFY_DAILY_LIMIT_VIEW
            || v6 != VistaActual.MODIFY_DAILY_LIMIT_VIEW
            || res.vista != VistaActual.MODIFY_DAILY_LIMIT_ERROR_VIEW
            || res.guardadoExitoso
            || !res.campoResaltadoRojo
            || !MENSAJE_EXCESO_LIMITE.equals(res.mensajeError)
            || Double.compare(service.getLimiteMaximoDiarioActual(), 3000.00) != 0) {
            throw new AssertionError("Falló el Caso 26: validación de límite diario excedido (15000 soles)");
        }

        System.out.println("Caso 26 OK: campo en rojo y mensaje de exceso de límite validados correctamente.");
    }
}