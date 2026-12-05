package PruebaScotiabankJava;

import java.util.List;

public class MovimientosCuentaSueldoScotiaMain {

    static final String CUENTA_OBJETIVO = "Cuenta Sueldo Scotia";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        ACCOUNT_MOVEMENTS_VIEW,
        ERROR_VIEW
    }

    static class CuentaMovimientosService {
        private String cuentaActivaEnMovimientos = "";
        private final List<String> cuentasDisponibles = List.of(
            "Cuenta Sueldo Scotia",
            "Cuenta Ahorros Soles",
            "Cuenta CTS"
        );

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

        VistaActual abrirMovimientosDeCuenta(VistaActual vistaActual, String nombreCuenta) {
            if (vistaActual == VistaActual.HOME_VIEW && cuentasDisponibles.contains(nombreCuenta)) {
                this.cuentaActivaEnMovimientos = nombreCuenta;
                return VistaActual.ACCOUNT_MOVEMENTS_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        String getCuentaActivaEnMovimientos() {
            return cuentaActivaEnMovimientos;
        }
    }

    public static void main(String[] args) {
        CuentaMovimientosService service = new CuentaMovimientosService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirMovimientosDeCuenta(v2, CUENTA_OBJETIVO);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Cuenta consultada: " + service.getCuentaActivaEnMovimientos());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.ACCOUNT_MOVEMENTS_VIEW
            || !CUENTA_OBJETIVO.equals(service.getCuentaActivaEnMovimientos())) {
            throw new AssertionError("Falló el Caso 13: ver movimientos de Cuenta Sueldo Scotia");
        }

        System.out.println("Caso 13 OK: movimientos de 'Cuenta Sueldo Scotia' cargados correctamente.");
    }
}