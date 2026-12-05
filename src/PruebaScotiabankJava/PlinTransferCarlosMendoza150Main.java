package PruebaScotiabankJava;

public class PlinTransferCarlosMendoza150Main {

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        PLIN_VIEW,
        PLIN_CONTACT_SELECTED_VIEW,
        TRANSFER_SUCCESS_VIEW,
        ERROR_VIEW
    }

    static class PlinTransferService {
        private double saldoDisponible;

        PlinTransferService(double saldoInicial) {
            this.saldoDisponible = saldoInicial;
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

        VistaActual abrirPlinDesdeHome(VistaActual vistaActual) {
            return vistaActual == VistaActual.HOME_VIEW
                ? VistaActual.PLIN_VIEW
                : vistaActual;
        }

        VistaActual seleccionarContactoPlin(VistaActual vistaActual, String contacto) {
            if (vistaActual == VistaActual.PLIN_VIEW && "Carlos Mendoza".equalsIgnoreCase(contacto)) {
                return VistaActual.PLIN_CONTACT_SELECTED_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        VistaActual confirmarYEnviarPlin(VistaActual vistaActual, double monto) {
            if (vistaActual == VistaActual.PLIN_CONTACT_SELECTED_VIEW && monto > 0 && monto <= saldoDisponible) {
                saldoDisponible -= monto;
                return VistaActual.TRANSFER_SUCCESS_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        double getSaldoDisponible() {
            return saldoDisponible;
        }
    }

    public static void main(String[] args) {
        PlinTransferService service = new PlinTransferService(1000.00);

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirPlinDesdeHome(v2);
        VistaActual v4 = service.seleccionarContactoPlin(v3, "Carlos Mendoza");
        VistaActual v5 = service.confirmarYEnviarPlin(v4, 150.00);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4: " + v4);
        System.out.println("Paso 5: " + v5);
        System.out.println("Saldo restante: S/." + service.getSaldoDisponible());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.PLIN_VIEW
            || v4 != VistaActual.PLIN_CONTACT_SELECTED_VIEW
            || v5 != VistaActual.TRANSFER_SUCCESS_VIEW) {
            throw new AssertionError("Falló el Caso 5: transferencia Plin a Carlos Mendoza por S/.150");
        }

        System.out.println("Caso 5 OK: transferencia Plin a Carlos Mendoza por S/.150 completada.");
    }
}