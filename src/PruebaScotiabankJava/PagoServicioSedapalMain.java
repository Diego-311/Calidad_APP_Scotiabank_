package PruebaScotiabankJava;

import java.util.Locale;
import java.util.Map;

public class PagoServicioSedapalMain {

    static final String PROVEEDOR_SERVICIO = "Sedapal";
    static final String RUBRO_SERVICIO = "Agua";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        SERVICE_PAY_VIEW,
        DEBT_CONSULTED_VIEW,
        PAYMENT_SUCCESS_VIEW,
        ERROR_VIEW
    }

    static class ConsultaDeudaResultado {
        final VistaActual vista;
        final String proveedor;
        final String rubro;
        final double montoDeuda;

        ConsultaDeudaResultado(VistaActual vista, String proveedor, String rubro, double montoDeuda) {
            this.vista = vista;
            this.proveedor = proveedor;
            this.rubro = rubro;
            this.montoDeuda = montoDeuda;
        }
    }

    static class PagoSedapalService {
        private double saldoDisponible;
        private double ultimaDeudaConsultada;
        private final Map<String, Double> deudasPorProveedor = Map.of(
            "Sedapal", 64.50,
            "Enel", 118.20
        );

        PagoSedapalService(double saldoInicial) {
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

        VistaActual abrirPagarServiciosDesdeHome(VistaActual vistaActual) {
            return vistaActual == VistaActual.HOME_VIEW
                ? VistaActual.SERVICE_PAY_VIEW
                : vistaActual;
        }

        ConsultaDeudaResultado consultarDeuda(VistaActual vistaActual, String proveedor, String rubro) {
            if (vistaActual == VistaActual.SERVICE_PAY_VIEW && deudasPorProveedor.containsKey(proveedor)) {
                this.ultimaDeudaConsultada = deudasPorProveedor.get(proveedor);
                return new ConsultaDeudaResultado(
                    VistaActual.DEBT_CONSULTED_VIEW,
                    proveedor,
                    rubro,
                    this.ultimaDeudaConsultada
                );
            }
            return new ConsultaDeudaResultado(VistaActual.ERROR_VIEW, proveedor, rubro, 0.0);
        }

        VistaActual pagarAhora(VistaActual vistaActual) {
            if (vistaActual == VistaActual.DEBT_CONSULTED_VIEW
                && ultimaDeudaConsultada > 0
                && ultimaDeudaConsultada <= saldoDisponible) {
                saldoDisponible -= ultimaDeudaConsultada;
                return VistaActual.PAYMENT_SUCCESS_VIEW;
            }
            return VistaActual.ERROR_VIEW;
        }

        double getSaldoDisponible() {
            return saldoDisponible;
        }

        double getUltimaDeudaConsultada() {
            return ultimaDeudaConsultada;
        }
    }

    public static void main(String[] args) {
        PagoSedapalService service = new PagoSedapalService(800.00);

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirPagarServiciosDesdeHome(v2);
        ConsultaDeudaResultado consulta = service.consultarDeuda(v3, PROVEEDOR_SERVICIO, RUBRO_SERVICIO);
        VistaActual v5 = service.pagarAhora(consulta.vista);

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.printf(
            Locale.US,
            "Paso 4 - %s (%s): %s | Deuda: S/ %.2f%n",
            consulta.proveedor,
            consulta.rubro,
            consulta.vista,
            consulta.montoDeuda
        );
        System.out.println("Paso 5: " + v5);
        System.out.printf(Locale.US, "Saldo restante: S/ %.2f%n", service.getSaldoDisponible());

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.SERVICE_PAY_VIEW
            || consulta.vista != VistaActual.DEBT_CONSULTED_VIEW
            || v5 != VistaActual.PAYMENT_SUCCESS_VIEW) {
            throw new AssertionError("Falló el Caso 20: pago de servicio Sedapal");
        }

        System.out.println("Caso 20 OK: deuda de Sedapal consultada y pagada correctamente.");
    }
}