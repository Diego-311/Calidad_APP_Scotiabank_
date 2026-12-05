package PruebaScotiabankJava;

public class TransferenciaCuentasPropias200Main {

    static final double MONTO_TRANSFERENCIA = 200.00;

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        TRANSFER_STEP1_VIEW,
        TRANSFER_OWN_AMOUNT_VIEW,
        TRANSFER_STEP2_VIEW,
        TRANSFER_OWN_SUCCESS_VIEW,
        ERROR_VIEW
    }

    static class TransferenciaPropiasService {
        private double saldoCuentaOrigen;
        private double saldoCuentaDestino;

        TransferenciaPropiasService(double saldoOrigenInicial, double saldoDestinoInicial) {
            this.saldoCuentaOrigen = saldoOrigenInicial;
            this.saldoCuentaDestino = saldoDestinoInicial;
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

        VistaActual seleccionarAPropias(VistaActual vistaActual) {
            return vistaActual == VistaActual.TRANSFER_STEP1_VIEW
                ? VistaActual.TRANSFER_OWN_AMOUNT_VIEW
                : vistaActual;
        }

        VistaActual ingresarMontoYContinuar(VistaActual vistaActual, double monto) {
            if (vistaActual == VistaActual.TRANSFER_OWN_AMOUNT_VIEW
                && monto > 0
                && monto <= saldoCuentaOrigen) {
                return VistaActual.TRANSFER_STEP2_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual confirmarYTransferir(VistaActual vistaActual, double monto) {
            if (vistaActual == VistaActual.TRANSFER_STEP2_VIEW
                && monto > 0
                && monto <= saldoCuentaOrigen) {
                saldoCuentaOrigen -= monto;
                saldoCuentaDestino += monto;
                return VistaActual.TRANSFER_OWN_SUCCESS_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        double getSaldoCuentaOrigen() {
            return saldoCuentaOrigen;
        }

        double getSaldoCuentaDestino() {
            return saldoCuentaDestino;
        }
    }

    public static void main(String[] args) {
        TransferenciaPropiasService service = new TransferenciaPropiasService(1500.00, 300.00);

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.seleccionarTransferirEnOperacionesFrecuentes(v2);
        VistaActual v4 = service.seleccionarAPropias(v3);
        VistaActual v5 = service.ingresarMontoYContinuar(v4, MONTO_TRANSFERENCIA);
        VistaActual v6 = service.confirmarYTransferir(v5, MONTO_TRANSFERENCIA);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Paso 6: " + v6);
        System.out.printf(java.util.Locale.US, "Saldo cuenta origen: S/ %.2f%n", service.getSaldoCuentaOrigen());
        System.out.printf(java.util.Locale.US, "Saldo cuenta destino: S/ %.2f%n", service.getSaldoCuentaDestino());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.TRANSFER_STEP1_VIEW
            || v4 != VistaActual.TRANSFER_OWN_AMOUNT_VIEW
            || v5 != VistaActual.TRANSFER_STEP2_VIEW
            || v6 != VistaActual.TRANSFER_OWN_SUCCESS_VIEW) {
            throw new AssertionError("Falló el Caso 15: transferencia a cuentas propias por S/ 200.00");
        }

        System.out.println("Caso 15 OK: transferencia a cuentas propias por S/ 200.00 completada.");
    }
}