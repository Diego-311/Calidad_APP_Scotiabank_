package PruebaScotiabankJava;

import java.util.Locale;

public class TransferenciaOtrosBancosCci300Main {

    static final String CCI_PRUEBA = "00900100123456789011";
    static final double MONTO_TRANSFERENCIA = 300.00;
    static final String TOKEN_DIGITAL_VALIDO = "654321";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        TRANSFER_STEP1_VIEW,
        TRANSFER_CCI_FORM_VIEW,
        TRANSFER_CCI_TOKEN_VIEW,
        TRANSFER_CCI_SUCCESS_VIEW,
        ERROR_VIEW
    }

    static class TransferenciaCciService {
        private double saldoCuentaOrigen;

        TransferenciaCciService(double saldoOrigenInicial) {
            this.saldoCuentaOrigen = saldoOrigenInicial;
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

        VistaActual ingresarCciYMonto(VistaActual vistaActual, String cci, double monto) {
            boolean cciValido = cci != null && cci.matches("\\d{20}");
            boolean montoValido = monto > 0 && monto <= saldoCuentaOrigen;
            if (vistaActual == VistaActual.TRANSFER_CCI_FORM_VIEW && cciValido && montoValido) {
                return VistaActual.TRANSFER_CCI_TOKEN_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual confirmarConTokenDigital(VistaActual vistaActual, double monto, String tokenDigital) {
            boolean tokenValido = tokenDigital != null && tokenDigital.matches("\\d{6}")
                && TOKEN_DIGITAL_VALIDO.equals(tokenDigital);
            boolean montoValido = monto > 0 && monto <= saldoCuentaOrigen;
            if (vistaActual == VistaActual.TRANSFER_CCI_TOKEN_VIEW && tokenValido && montoValido) {
                saldoCuentaOrigen -= monto;
                return VistaActual.TRANSFER_CCI_SUCCESS_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        double getSaldoCuentaOrigen() {
            return saldoCuentaOrigen;
        }
    }

    public static void main(String[] args) {
        TransferenciaCciService service = new TransferenciaCciService(1200.00);

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.seleccionarTransferirEnOperacionesFrecuentes(v2);
        VistaActual v4 = service.seleccionarOtrosBancosCci(v3);
        VistaActual v5 = service.ingresarCciYMonto(v4, CCI_PRUEBA, MONTO_TRANSFERENCIA);
        VistaActual v6 = service.confirmarConTokenDigital(v5, MONTO_TRANSFERENCIA, TOKEN_DIGITAL_VALIDO);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Paso 6: " + v6);
        System.out.printf(Locale.US, "Saldo cuenta origen: S/ %.2f%n", service.getSaldoCuentaOrigen());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.TRANSFER_STEP1_VIEW
            || v4 != VistaActual.TRANSFER_CCI_FORM_VIEW
            || v5 != VistaActual.TRANSFER_CCI_TOKEN_VIEW
            || v6 != VistaActual.TRANSFER_CCI_SUCCESS_VIEW) {
            throw new AssertionError("Falló el Caso 17: transferencia CCI a otros bancos por S/ 300.00");
        }

        System.out.println("Caso 17 OK: transferencia CCI por S/ 300.00 confirmada con Token Digital.");
    }
}