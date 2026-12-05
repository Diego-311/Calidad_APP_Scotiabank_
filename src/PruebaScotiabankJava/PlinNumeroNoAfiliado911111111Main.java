package PruebaScotiabankJava;

import java.util.Set;

public class PlinNumeroNoAfiliado911111111Main {

    static final String ALERTA_NO_AFILIADO =
        "El número ingresado no se encuentra afiliado a Plin ni a entidades interoperables";

    enum VistaActual {
        LOGIN_BIOMETRIC_VIEW,
        DIGITAL_KEY_LOGIN_VIEW,
        HOME_VIEW,
        PLIN_VIEW,
        PLIN_ALERT_VIEW,
        ERROR_VIEW
    }

    static class ResultadoValidacionPlin {
        final VistaActual vista;
        final boolean operacionDetenida;
        final String mensajeAlerta;

        ResultadoValidacionPlin(VistaActual vista, boolean operacionDetenida, String mensajeAlerta) {
            this.vista = vista;
            this.operacionDetenida = operacionDetenida;
            this.mensajeAlerta = mensajeAlerta;
        }
    }

    static class PlinAfiliacionService {
        private final Set<String> numerosAfiliados = Set.of("987654321", "999888777");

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

        ResultadoValidacionPlin validarNumeroDestinoPlin(VistaActual vistaActual, String numeroDestino) {
            if (vistaActual != VistaActual.PLIN_VIEW) {
                return new ResultadoValidacionPlin(VistaActual.ERROR_VIEW, true, "Vista inválida");
            }
            if (numeroDestino == null || !numerosAfiliados.contains(numeroDestino)) {
                return new ResultadoValidacionPlin(
                    VistaActual.PLIN_ALERT_VIEW,
                    true,
                    ALERTA_NO_AFILIADO
                );
            }
            return new ResultadoValidacionPlin(VistaActual.PLIN_VIEW, false, "");
        }
    }

    public static void main(String[] args) {
        PlinAfiliacionService service = new PlinAfiliacionService();

        VistaActual v1 = service.abrirClaveDigitalDesdeBiometria(VistaActual.LOGIN_BIOMETRIC_VIEW);
        VistaActual v2 = service.ingresarConClaveDigital(v1, "123456");
        VistaActual v3 = service.abrirPlinDesdeHome(v2);
        ResultadoValidacionPlin res = service.validarNumeroDestinoPlin(v3, "911111111");

        System.out.println("Paso 1: " + v1);
        System.out.println("Paso 2: " + v2);
        System.out.println("Paso 3: " + v3);
        System.out.println("Paso 4 - Vista: " + res.vista);
        System.out.println("Paso 4 - Operación detenida: " + res.operacionDetenida);
        System.out.println("Paso 4 - Alerta: " + res.mensajeAlerta);

        if (v1 != VistaActual.DIGITAL_KEY_LOGIN_VIEW
            || v2 != VistaActual.HOME_VIEW
            || v3 != VistaActual.PLIN_VIEW
            || !res.operacionDetenida
            || !ALERTA_NO_AFILIADO.equals(res.mensajeAlerta)) {
            throw new AssertionError("Falló el Caso 8: validación de número no afiliado 911111111");
        }

        System.out.println("Caso 8 OK: operación detenida y alerta validada correctamente.");
    }
}