package PruebaScotiabankJava;

public class TransferenciaCciIncompletoMain {

    static final String CCI_INCOMPLETO = "002-191-12345";
    static final String ALERTA_CCI_INCOMPLETO =
        "El número de CCI debe tener 20 dígitos.";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        TRANSFER_STEP1_VIEW,
        TRANSFER_CCI_FORM_VIEW,
        TRANSFER_CCI_VALIDATION_ERROR_VIEW,
        ERROR_VIEW
    }

    static class ResultadoValidacionCci {
        final VistaActual vista;
        final boolean avanceBloqueado;
        final int digitosDetectados;
        final String mensajeError;

        ResultadoValidacionCci(
            VistaActual vista,
            boolean avanceBloqueado,
            int digitosDetectados,
            String mensajeError
        ) {
            this.vista = vista;
            this.avanceBloqueado = avanceBloqueado;
            this.digitosDetectados = digitosDetectados;
            this.mensajeError = mensajeError;
        }
    }

    static class TransferenciaCciValidacionService {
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

        VistaActual seleccionarTransferirEnOperacionesFrecuentes(VistaActual vistaActual) {
            return vistaActual == VistaActual.HOME_VIEW
                ? VistaActual.TRANSFER_STEP1_VIEW
                : vistaActual;
        }

        VistaActual seleccionarOtrosBancosCci(VistaActual vistaActual) {
            return vistaActual == VistaActual.TRANSFER_STEP1_VIEW
                ? VistaActual.TRANSFER_CCI_FORM_VIEW
                : vistaActual;
        }

        ResultadoValidacionCci presionarContinuarConCci(VistaActual vistaActual, String cciIngresado) {
            if (vistaActual != VistaActual.TRANSFER_CCI_FORM_VIEW) {
                return new ResultadoValidacionCci(VistaActual.ERROR_VIEW, true, 0, "Vista inválida");
            }

            String soloDigitos = cciIngresado == null ? "" : cciIngresado.replaceAll("\\D", "");
            int longitud = soloDigitos.length();

            if (longitud != 20) {
                return new ResultadoValidacionCci(
                    VistaActual.TRANSFER_CCI_VALIDATION_ERROR_VIEW,
                    true,
                    longitud,
                    ALERTA_CCI_INCOMPLETO
                );
            }

            return new ResultadoValidacionCci(
                VistaActual.TRANSFER_CCI_FORM_VIEW,
                false,
                longitud,
                ""
            );
        }
    }

    public static void main(String[] args) {
        TransferenciaCciValidacionService service = new TransferenciaCciValidacionService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.seleccionarTransferirEnOperacionesFrecuentes(v2);
        VistaActual v4 = service.seleccionarOtrosBancosCci(v3);
        ResultadoValidacionCci res = service.presionarContinuarConCci(v4, CCI_INCOMPLETO);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5 - Vista: " + res.vista);
        System.out.println("Paso 5 - Dígitos detectados: " + res.digitosDetectados);
        System.out.println("Paso 5 - Avance bloqueado: " + res.avanceBloqueado);
        System.out.println("Paso 5 - Mensaje: " + res.mensajeError);

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.TRANSFER_STEP1_VIEW
            || v4 != VistaActual.TRANSFER_CCI_FORM_VIEW
            || res.vista != VistaActual.TRANSFER_CCI_VALIDATION_ERROR_VIEW
            || !res.avanceBloqueado
            || !ALERTA_CCI_INCOMPLETO.equals(res.mensajeError)) {
            throw new AssertionError("Falló el Caso 18: validación de CCI incompleto al presionar Continuar");
        }

        System.out.println("Caso 18 OK: avance bloqueado y error de CCI incompleto validado correctamente.");
    }
}