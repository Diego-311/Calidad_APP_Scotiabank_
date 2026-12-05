package PruebaScotiabankJava;

import java.util.List;
import java.util.Map;

public class MovimientosCuentaScotiaAhorroDigitalNuevaMain {

    static final String CUENTA_OBJETIVO = "Cuenta Scotia Ahorro Digital (Nueva)";
    static final String SALDO_ESPERADO = "S/ 0.00";
    static final String MENSAJE_SIN_MOVIMIENTOS = "Aún no registras movimientos en esta cuenta";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        ACCOUNTS_VIEW,
        ACCOUNT_MOVEMENTS_EMPTY_VIEW,
        ERROR_VIEW
    }

    static class EstadoMovimientosCuenta {
        final VistaActual vista;
        final String nombreCuenta;
        final String saldoFormateado;
        final boolean panelIlustrativoVisible;
        final String mensajeEstado;

        EstadoMovimientosCuenta(
            VistaActual vista,
            String nombreCuenta,
            String saldoFormateado,
            boolean panelIlustrativoVisible,
            String mensajeEstado
        ) {
            this.vista = vista;
            this.nombreCuenta = nombreCuenta;
            this.saldoFormateado = saldoFormateado;
            this.panelIlustrativoVisible = panelIlustrativoVisible;
            this.mensajeEstado = mensajeEstado;
        }
    }

    static class CuentasYMovimientosService {
        private final Map<String, Double> saldosPorCuenta = Map.of(
            "Cuenta Scotia Ahorro Digital (Nueva)", 0.00,
            "Cuenta Sueldo Scotia", 1540.75
        );

        private final Map<String, List<String>> movimientosPorCuenta = Map.of(
            "Cuenta Scotia Ahorro Digital (Nueva)", List.of(),
            "Cuenta Sueldo Scotia", List.of("Abono planilla - S/ 1540.75")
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

        VistaActual abrirCuentasDesdeHome(VistaActual vistaActual) {
            return vistaActual == VistaActual.HOME_VIEW
                ? VistaActual.ACCOUNTS_VIEW
                : vistaActual;
        }

        EstadoMovimientosCuenta verMovimientoDeCuenta(VistaActual vistaActual, String nombreCuenta) {
            if (vistaActual != VistaActual.ACCOUNTS_VIEW || !saldosPorCuenta.containsKey(nombreCuenta)) {
                return new EstadoMovimientosCuenta(
                    VistaActual.ERROR_VIEW,
                    nombreCuenta,
                    "",
                    false,
                    "No se pudo abrir la cuenta"
                );
            }

            double saldo = saldosPorCuenta.get(nombreCuenta);
            String saldoTexto = String.format(java.util.Locale.US, "S/ %.2f", saldo);
            List<String> movs = movimientosPorCuenta.getOrDefault(nombreCuenta, List.of());

            if (movs.isEmpty()) {
                return new EstadoMovimientosCuenta(
                    VistaActual.ACCOUNT_MOVEMENTS_EMPTY_VIEW,
                    nombreCuenta,
                    saldoTexto,
                    true,
                    MENSAJE_SIN_MOVIMIENTOS
                );
            }

            return new EstadoMovimientosCuenta(
                VistaActual.ACCOUNT_MOVEMENTS_EMPTY_VIEW,
                nombreCuenta,
                saldoTexto,
                false,
                "Movimientos cargados: " + movs.size()
            );
        }
    }

    public static void main(String[] args) {
        CuentasYMovimientosService service = new CuentasYMovimientosService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirCuentasDesdeHome(v2);
        EstadoMovimientosCuenta estado = service.verMovimientoDeCuenta(v3, CUENTA_OBJETIVO);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4 - Vista: " + estado.vista);
        System.out.println("Paso 4 - Cuenta: " + estado.nombreCuenta);
        System.out.println("Paso 4 - Saldo: " + estado.saldoFormateado);
        System.out.println("Paso 4 - Panel ilustrativo visible: " + estado.panelIlustrativoVisible);
        System.out.println("Paso 4 - Mensaje: " + estado.mensajeEstado);

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.ACCOUNTS_VIEW
            || estado.vista != VistaActual.ACCOUNT_MOVEMENTS_EMPTY_VIEW
            || !SALDO_ESPERADO.equals(estado.saldoFormateado)
            || !estado.panelIlustrativoVisible
            || !MENSAJE_SIN_MOVIMIENTOS.equals(estado.mensajeEstado)) {
            throw new AssertionError("Falló el Caso 14: movimientos vacíos en Cuenta Scotia Ahorro Digital (Nueva)");
        }

        System.out.println("Caso 14 OK: saldo 'S/ 0.00' y mensaje sin movimientos validados correctamente.");
    }
}