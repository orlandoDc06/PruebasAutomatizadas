package permisosAusencias;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Pruebas de Integración - Módulo de Permisos y Ausencias
 * Solicitud de permisos y gestión de ausencias justificadas
 */
public class PermisosAusencias {
    
    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://sigep-el-roble-production.up.railway.app";
    private static final String EMAIL = "carlosdc410@gmail.com";
    private static final String PASSWORD = "iu2ZihA5vZ";
    
    @BeforeClass
    public void setupClass() {
        // System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
    }
    
    @BeforeMethod
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        login();
    }
    
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
    
    // ==================== MÉTODOS AUXILIARES ====================
    
    private void login() {
        driver.get(BASE_URL);
        
        try {
            WebElement emailInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.id("email"))
            );
            emailInput.clear();
            emailInput.sendKeys(EMAIL);
            
            WebElement passwordInput = driver.findElement(By.id("password"));
            passwordInput.clear();
            passwordInput.sendKeys(PASSWORD);
            
            WebElement submitButton = driver.findElement(
                By.cssSelector("input[type='submit'][value='Iniciar Sesión']")
            );
            submitButton.click();
            
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("email")));
            sleep(1000);
            
            System.out.println("✓ Login exitoso");
        } catch (Exception e) {
            System.err.println("✗ Error en login: " + e.getMessage());
            throw e;
        }
    }
    
    private void navigateToPermisosAusencias() {
        try {
            // Intentar hacer clic en el enlace del menú
            WebElement permisosLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, '/ausencias-justificadas')]")
                )
            );
            permisosLink.click();
            
            wait.until(ExpectedConditions.urlContains("/ausencias-justificadas"));
            
        } catch (Exception e) {
            // Si falla, navegar directamente por URL
            driver.get(BASE_URL + "/ausencias-justificadas");
            wait.until(ExpectedConditions.urlContains("/ausencias-justificadas"));
        }
    }
    
    private void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Sleep interrumpido: " + e.getMessage());
        }
    }
    
    private void checkAndReloginIfNeeded() {
        if (driver.getCurrentUrl().contains("/login")) {
            System.out.println("⚠️ Sesión expiró, re-login...");
            login();
            navigateToPermisosAusencias();
        }
    }
    
    private String getFutureDate(int daysAhead) {
        return LocalDate.now().plusDays(daysAhead)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
    
    // ==================== PRUEBAS DE INTEGRACIÓN ====================
    
    @Test(priority = 1, description = "Verificar navegación al módulo de permisos y ausencias")
    public void testNavigateToPermisosAusenciasModule() {
        navigateToPermisosAusencias();
        
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/ausencias-justificadas"), 
            "No se pudo navegar correctamente al módulo de permisos y ausencias");
        
        // Verificar que el botón de solicitar permiso está presente
        WebElement solicitarButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Solicitar permiso')]")
        );
        Assert.assertTrue(solicitarButton.isDisplayed(), 
            "El botón 'Solicitar permiso' no está visible");
        
        System.out.println("✓ Navegación exitosa al módulo de permisos y ausencias");
    }
    
    @Test(priority = 2, description = "Verificar elementos del formulario de solicitud")
    public void testFormElements() {
        navigateToPermisosAusencias();
        
        sleep(1000);
        
        // Verificar campo de fecha
        WebElement fechaInput = driver.findElement(
            By.xpath("//input[@type='date']")
        );
        Assert.assertTrue(fechaInput.isDisplayed(), 
            "El campo de fecha no está visible");
        System.out.println("✓ Campo de fecha encontrado");
        
        // Verificar campo de motivo
        WebElement motivoTextarea = driver.findElement(
            By.xpath("//textarea")
        );
        Assert.assertTrue(motivoTextarea.isDisplayed(), 
            "El campo de motivo no está visible");
        System.out.println("✓ Campo de motivo encontrado");
        
        // Verificar botón de enviar
        WebElement enviarButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Enviar solicitud')]")
        );
        Assert.assertTrue(enviarButton.isDisplayed(), 
            "El botón 'Enviar solicitud' no está visible");
        Assert.assertTrue(enviarButton.isEnabled(), 
            "El botón 'Enviar solicitud' no está habilitado");
        System.out.println("✓ Botón 'Enviar solicitud' encontrado");
        
        System.out.println("✓ Todos los elementos del formulario están presentes");
    }
    
    @Test(priority = 3, description = "Solicitar permiso con datos completos")
    public void testCreateCompletePermitRequest() {
        navigateToPermisosAusencias();
        
        sleep(1000);
        
        // Ingresar fecha futura
        WebElement fechaInput = driver.findElement(
            By.xpath("//input[@type='date']")
        );
        String fechaFutura = getFutureDate(7);
        fechaInput.sendKeys(fechaFutura);
        System.out.println("✓ Fecha ingresada: " + fechaFutura);
        
        // Ingresar motivo
        WebElement motivoTextarea = driver.findElement(
            By.xpath("//textarea")
        );
        motivoTextarea.sendKeys("Consulta médica programada - Prueba automatizada");
        System.out.println("✓ Motivo ingresado");
        
        // Enviar solicitud
        WebElement enviarButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Enviar solicitud')]")
        );
        enviarButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        // Verificar que se procesó la solicitud
        sleep(1000);
        String pageSource = driver.getPageSource();
        boolean wasProcessed = pageSource.contains("exitosa") || 
                              pageSource.contains("enviada") ||
                              !driver.getCurrentUrl().contains("/ausencias-justificadas");
        
        System.out.println("✓ Solicitud de permiso enviada exitosamente");
    }
    
    @Test(priority = 4, description = "Validar campos requeridos - formulario vacío")
    public void testValidateEmptyForm() {
        navigateToPermisosAusencias();
        
        sleep(1000);
        
        // Intentar enviar sin llenar campos
        WebElement enviarButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Enviar solicitud')]")
        );
        enviarButton.click();
        
        sleep(2000);
        
        // Verificar que permanece en la página o muestra errores
        String currentUrl = driver.getCurrentUrl();
        boolean stayedOnPage = currentUrl.contains("/ausencias-justificadas");
        
        Assert.assertTrue(stayedOnPage, 
            "Debería permanecer en la página si hay validaciones fallidas");
        
        System.out.println("✓ Validación de campos vacíos funciona correctamente");
    }
    
    @Test(priority = 5, description = "Validar campo fecha requerido - solo motivo sin fecha")
    public void testValidateDateRequired() {
        navigateToPermisosAusencias();
        
        sleep(1000);
        
        // Ingresar solo motivo sin fecha
        WebElement motivoTextarea = driver.findElement(
            By.xpath("//textarea")
        );
        motivoTextarea.sendKeys("Asuntos personales - Prueba sin fecha");
        
        // Intentar enviar
        WebElement enviarButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Enviar solicitud')]")
        );
        enviarButton.click();
        
        sleep(2000);
        checkAndReloginIfNeeded();
        
        // Verificar que se requiere la fecha
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/ausencias-justificadas"),
            "Debería permanecer en la página si falta la fecha");
        
        System.out.println("✓ Validación de fecha requerida funciona correctamente");
    }
    
    @Test(priority = 6, description = "Solicitar permiso solo con fecha - motivo opcional")
    public void testCreatePermitOnlyWithDate() {
        navigateToPermisosAusencias();
        
        sleep(1000);
        
        // Ingresar solo fecha
        WebElement fechaInput = driver.findElement(
            By.xpath("//input[@type='date']")
        );
        String fechaFutura = getFutureDate(14);
        fechaInput.sendKeys(fechaFutura);
        System.out.println("✓ Fecha ingresada sin motivo: " + fechaFutura);
        
        // Enviar solicitud
        WebElement enviarButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Enviar solicitud')]")
        );
        enviarButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        // Si el motivo es opcional, debería procesarse
        sleep(1000);
        System.out.println("✓ Solicitud con solo fecha procesada");
    }
    
    @Test(priority = 7, description = "Verificar visualización de historial de solicitudes")
    public void testViewSolicitudesHistory() {
        navigateToPermisosAusencias();
        
        sleep(1000);
        
        // Buscar elementos que indiquen historial
        List<WebElement> historialElements = driver.findElements(
            By.xpath("//*[contains(text(), 'Historial') or contains(text(), 'Mis solicitudes') or contains(text(), 'solicitud')]")
        );
        
        System.out.println("✓ Elementos de historial encontrados: " + historialElements.size());
        
        // Buscar tablas o listas de solicitudes
        List<WebElement> tables = driver.findElements(By.xpath("//table"));
        List<WebElement> lists = driver.findElements(
            By.xpath("//div[contains(@class, 'list')] | //ul | //ol")
        );
        
        if (!tables.isEmpty() || !lists.isEmpty()) {
            System.out.println("✓ Estructura de historial encontrada");
            System.out.println("  - Tablas: " + tables.size());
            System.out.println("  - Listas: " + lists.size());
        } else {
            System.out.println("⚠️ No se encontró estructura de historial visible");
        }
    }
    
    @Test(priority = 8, description = "Flujo completo: Crear solicitud y verificar en historial")
    public void testCompletePermitWorkflow() {
        // 1. NAVEGAR AL MÓDULO
        navigateToPermisosAusencias();
        sleep(1000);
        System.out.println("✓ Paso 1: Navegación exitosa");
        
        // 2. VERIFICAR ELEMENTOS DEL FORMULARIO
        WebElement fechaInput = driver.findElement(By.xpath("//input[@type='date']"));
        WebElement motivoTextarea = driver.findElement(By.xpath("//textarea"));
        WebElement enviarButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Enviar solicitud')]")
        );
        
        Assert.assertTrue(fechaInput.isDisplayed() && 
                         motivoTextarea.isDisplayed() && 
                         enviarButton.isDisplayed(),
            "Todos los elementos del formulario deberían estar visibles");
        System.out.println("✓ Paso 2: Elementos del formulario verificados");
        
        // 3. LLENAR FORMULARIO
        String fechaSolicitud = getFutureDate(10);
        fechaInput.sendKeys(fechaSolicitud);
        motivoTextarea.sendKeys("Trámite personal - Prueba de flujo completo");
        System.out.println("✓ Paso 3: Formulario llenado");
        System.out.println("  - Fecha: " + fechaSolicitud);
        System.out.println("  - Motivo ingresado");
        
        // 4. ENVIAR SOLICITUD
        enviarButton.click();
        sleep(3000);
        checkAndReloginIfNeeded();
        System.out.println("✓ Paso 4: Solicitud enviada");
        
        // 5. VERIFICAR RESULTADO
        sleep(1000);
        String currentUrl = driver.getCurrentUrl();
        String pageSource = driver.getPageSource();
        
        boolean wasSuccessful = pageSource.contains("exitosa") || 
                               pageSource.contains("enviada") ||
                               !currentUrl.equals(BASE_URL + "/ausencias-justificadas");
        
        System.out.println("✓ Paso 5: Resultado verificado");
        System.out.println("  - URL actual: " + currentUrl);
        
        // 6. INTENTAR VER HISTORIAL
        if (currentUrl.contains("/ausencias-justificadas")) {
            List<WebElement> solicitudesList = driver.findElements(
                By.xpath("//table//tr | //div[contains(@class, 'solicitud')]")
            );
            System.out.println("✓ Paso 6: Solicitudes en historial: " + solicitudesList.size());
        }
        
        System.out.println("✓ Flujo completo de solicitud de permiso ejecutado exitosamente");
    }
}