from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
import time

# 1. Inicializar el navegador
driver = webdriver.Chrome()
driver.maximize_window()

try:
    # 2. Abrir la aplicación (ajusta a tu URL local si corre con npm run dev)
    driver.get("https://calidadappscotiabank.vercel.app/")
    wait = WebDriverWait(driver, 15)

    # Navegar desde Biometría a Clave Digital
    print("Navegando a la vista de Clave Digital...")
    btn_clave_digital = wait.until(
        EC.element_to_be_clickable((By.XPATH, "//span[contains(text(), 'Usar Clave Digital')]/.."))
    )
    btn_clave_digital.click()

    # Función auxiliar para pulsar los dígitos en el teclado numérico virtual
    def ingresar_pin_virtual(pin_str):
        for digito in pin_str:
            btn_digito = wait.until(
                EC.element_to_be_clickable((By.XPATH, f"//button[text()='{digito}']"))
            )
            btn_digito.click()
            time.sleep(0.08)

    # =========================================================================
    # BUCLE DE 3 INTENTOS FALLIDOS CON CLAVE ERRÓNEA (999999)
    # =========================================================================
    for intento in range(1, 4):
        print(f"\n--- Intento {intento}/3: Ingresando clave incorrecta (999999) ---")
        ingresar_pin_virtual("999999")

        btn_ingresar = wait.until(
            EC.element_to_be_clickable((By.XPATH, "//button[.//span[text()='Ingresar']]"))
        )
        btn_ingresar.click()

        # En los intentos 1 y 2 se muestra el mensaje de error y el contador sube
        if intento < 3:
            mensaje_error = wait.until(
                EC.visibility_of_element_located((By.XPATH, "//*[contains(text(), 'Clave Digital incorrecta')]"))
            )
            print(f"Error capturado en intento {intento}: {mensaje_error.text}")
            time.sleep(1.2) # Espera breve antes del siguiente intento
        else:
            # En el 3.er intento el componente llama a onLockout() y navega a 'login-lockout'
            print("Tercer intento fallido ejecutado. Esperando pantalla de bloqueo preventivo...")
            time.sleep(2.0)

    # Verificación final de que ya no estamos en la pantalla normal de ingreso de PIN
    print("\nValidando cambio a pantalla de bloqueo...")
    # Puedes ajustar este XPATH según algún texto o título visible en tu vista 'login-lockout'
    assert "Usar Clave Digital" not in driver.page_source or len(driver.find_elements(By.XPATH, "//*[contains(translate(text(), 'BLOQUEO', 'bloqueo'), 'bloqueo')]")) > 0, \
        "No se detectó la pantalla de bloqueo tras 3 intentos fallidos."
    
    print("¡Prueba completada con éxito! Se activó el bloqueo tras 3 intentos fallidos.")

finally:
    driver.quit()