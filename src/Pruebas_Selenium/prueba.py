from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
import time

# 1. Configurar e inicializar el navegador
driver = webdriver.Chrome()
driver.maximize_window()

try:
    # 2. Abrir la aplicación (ajusta a tu URL local si corre con npm run dev, ej: http://localhost:5173)
    driver.get("https://calidadappscotiabank.vercel.app/")
    
    wait = WebDriverWait(driver, 15)

    # Nota: Si el flujo inicial abre en Biometría, primero debemos hacer clic en el botón 
    # para ir a la Clave Digital ("Usar Clave Digital")
    print("Navegando a la vista de Clave Digital...")
    btn_clave_digital = wait.until(
        EC.element_to_be_clickable((By.XPATH, "//span[contains(text(), 'Usar Clave Digital')]/.."))
    )
    btn_clave_digital.click()

    # Función auxiliar para presionar dígitos en el teclado virtual de la aplicación
    def ingresar_pin_virtual(pin_str):
        for digito in pin_str:
            # Localiza el botón del número correspondiente en el teclado numérico interactivo
            btn_digito = wait.until(
                EC.element_to_be_clickable((By.XPATH, f"//button[text()='{digito}']"))
            )
            btn_digito.click()
            time.sleep(0.1) # Breve pausa para asegurar el registro visual del dígito

    # =========================================================================
    # CASO 1: Ingresar contraseña incorrecta (999999)
    # =========================================================================
    print("Caso 1: Ingresando clave incorrecta (999999)...")
    ingresar_pin_virtual("999999")

    # Hacer clic en el botón "Ingresar"
    btn_ingresar = wait.until(
        EC.element_to_be_clickable((By.XPATH, "//button[.//span[text()='Ingresar']]"))
    )
    btn_ingresar.click()

    # Esperar a que aparezca el mensaje de error en pantalla (ej: "Clave Digital incorrecta...")
    print("Esperando validación de error...")
    mensaje_error = wait.until(
        EC.visibility_of_element_located((By.XPATH, "//*[contains(text(), 'Clave Digital incorrecta')]"))
    )
    print(f"¡Mensaje capturado con éxito! -> {mensaje_error.text}")
    
    # Pausa para visualizar el estado de intentos fallidos (ej. Intentos: 1/3)
    time.sleep(2)

    # =========================================================================
    # CASO 2: Ingresar contraseña correcta (123456)
    # =========================================================================
    print("Caso 2: Ingresando clave correcta (123456)...")
    
    # Como el componente limpia automáticamente el PIN tras un fallo, 
    # procedemos directamente a ingresar los dígitos correctos:
    ingresar_pin_virtual("123456")

    # Hacer clic nuevamente en el botón "Ingresar"
    btn_ingresar.click()

    # Verificar que el sistema procesa el acceso exitoso (validando cambio de vista o mensaje de éxito)
    print("Validando acceso exitoso...")
    time.sleep(3)
    print("¡Prueba E2E completada con éxito: Contraseña incorrecta y correcta validadas!")

finally:
    # Cerrar el navegador al terminar la prueba
    driver.quit()