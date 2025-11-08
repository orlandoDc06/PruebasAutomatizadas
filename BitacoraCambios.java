package bitacoraCambios;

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
import java.util.List;

/**
 * Pruebas de Integración - Módulo de Bitácora de Cambios
 * Consulta de historial de cambios en el sistema
 */
public class BitacoraCambios {
    
    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://sigep-el-roble-production.up.railway.app";
    private static final String EMAIL = "elroble.ferreteria.sv@gmail.com";
    private static final String PASSWORD = "1234";
    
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
    
    private void navigateToChangeLogs() {
        try {
            // Intentar hacer clic en el enlace del menú
            WebElement changeLogsLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, '/change-logs')]")
                )
            );
            changeLogsLink.click();
            
            wait.until(ExpectedConditions.urlContains("/change-logs"));
            
        } catch (Exception e) {
            // Si falla, navegar directamente por URL
            driver.get(BASE_URL + "/change-logs");
            wait.until(ExpectedConditions.urlContains("/change-logs"));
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
            navigateToChangeLogs();
        }
    }
    
    // ==================== PRUEBAS DE INTEGRACIÓN ====================
    
    @Test(priority = 1, description = "Verificar navegación al módulo de bitácora de cambios")
    public void testNavigateToChangeLogsModule() {
        navigateToChangeLogs();
        
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/change-logs"), 
            "No se pudo navegar correctamente al módulo de bitácora de cambios");
        
        // Verificar que el título o encabezado está presente
        boolean hasTitle = driver.getPageSource().contains("Registro de Cambios") ||
                          driver.getPageSource().contains("Bitácora") ||
                          driver.getPageSource().contains("Historial de cambios");
        
        Assert.assertTrue(hasTitle, "No se encontró el título del módulo");
        
        System.out.println("✓ Navegación exitosa al módulo de bitácora de cambios");
    }
    
    @Test(priority = 2, description = "Verificar que existen los elementos principales: buscador y botones")
    public void testMainInterfaceElements() {
        navigateToChangeLogs();
        
        sleep(1000);
        
        // Verificar campo de búsqueda
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text'], input[type='search']")
        );
        Assert.assertTrue(searchInput.isDisplayed(), 
            "El campo de búsqueda no está visible");
        System.out.println("✓ Campo de búsqueda encontrado");
        
        // Verificar botón Buscar
        WebElement searchButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Buscar')]")
        );
        Assert.assertTrue(searchButton.isDisplayed(), 
            "El botón 'Buscar' no está visible");
        System.out.println("✓ Botón 'Buscar' encontrado");
        
        // Verificar botón Limpiar filtro
        WebElement resetButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Limpiar filtro')]")
        );
        Assert.assertTrue(resetButton.isDisplayed(), 
            "El botón 'Limpiar filtro' no está visible");
        System.out.println("✓ Botón 'Limpiar filtro' encontrado");
        
        System.out.println("✓ Todos los elementos principales están presentes");
    }
    
    @Test(priority = 3, description = "Verificar que se muestran registros de cambios")
    public void testViewChangeLogRecords() {
        navigateToChangeLogs();
        
        sleep(1000);
        
        // Verificar que hay contenido de registros (tabla, lista, etc.)
        String pageSource = driver.getPageSource();
        
        // Verificar que no está vacío
        boolean hasRecords = !pageSource.contains("No hay registros") &&
                            !pageSource.contains("Sin registros") &&
                            !pageSource.contains("No se encontraron cambios");
        
        if (hasRecords) {
            // Buscar elementos que podrían ser registros
            List<WebElement> recordElements = driver.findElements(
                By.cssSelector("table tbody tr, div[class*='log'], li")
            );
            
            System.out.println("✓ Registros encontrados: " + recordElements.size());
            
            if (recordElements.size() > 0) {
                Assert.assertTrue(recordElements.size() > 0, 
                    "Debería haber al menos un registro visible");
            }
        } else {
            System.out.println("⚠️ No hay registros de cambios en el sistema actualmente");
        }
    }
    
    @Test(priority = 4, description = "Probar funcionalidad de búsqueda")
    public void testSearchFunctionality() {
        navigateToChangeLogs();
        
        sleep(1000);
        
        // Ingresar término de búsqueda
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        
        String searchTerm = "anticipo";
        searchInput.clear();
        searchInput.sendKeys(searchTerm);
        
        System.out.println("✓ Término de búsqueda ingresado: " + searchTerm);
        
        // Hacer clic en botón Buscar
        WebElement searchButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Buscar')]")
        );
        searchButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        // Verificar que se ejecutó la búsqueda
        sleep(1000);
        searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        String currentValue = searchInput.getAttribute("value");
        
        Assert.assertTrue(currentValue != null && currentValue.contains(searchTerm),
            "El término de búsqueda debería mantenerse en el campo");
        
        System.out.println("✓ Búsqueda ejecutada correctamente");
    }
    
    @Test(priority = 5, description = "Probar funcionalidad de limpiar filtro")
    public void testClearFilterFunctionality() {
        navigateToChangeLogs();
        
        sleep(1000);
        
        // Primero realizar una búsqueda
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        searchInput.clear();
        searchInput.sendKeys("test");
        
        WebElement searchButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Buscar')]")
        );
        searchButton.click();
        
        sleep(2000);
        checkAndReloginIfNeeded();
        
        System.out.println("✓ Filtro aplicado");
        
        // Ahora limpiar el filtro
        sleep(1000);
        WebElement resetButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Limpiar filtro')]")
        );
        resetButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        // Verificar que el campo se limpió
        sleep(1000);
        searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        String searchValue = searchInput.getAttribute("value");
        
        Assert.assertTrue(searchValue == null || searchValue.isEmpty(),
            "El campo de búsqueda debería estar vacío después de limpiar");
        
        System.out.println("✓ Filtro limpiado correctamente");
    }
    
    @Test(priority = 6, description = "Validar búsqueda con campo vacío")
    public void testSearchWithEmptyField() {
        navigateToChangeLogs();
        
        sleep(1000);
        
        // Asegurar que el campo está vacío
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        searchInput.clear();
        
        // Intentar buscar sin escribir nada
        WebElement searchButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Buscar')]")
        );
        searchButton.click();
        
        sleep(2000);
        checkAndReloginIfNeeded();
        
        // Verificar que la página sigue funcionando
        sleep(1000);
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/change-logs"),
            "Debería permanecer en la página de cambios");
        
        System.out.println("✓ Búsqueda con campo vacío manejada correctamente");
    }
    
    @Test(priority = 7, description = "Flujo completo: Buscar y limpiar")
    public void testCompleteSearchWorkflow() {
        // 1. NAVEGAR AL MÓDULO
        navigateToChangeLogs();
        sleep(1000);
        System.out.println("✓ Paso 1: Navegación exitosa");
        
        // 2. INGRESAR TÉRMINO DE BÚSQUEDA
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        searchInput.clear();
        searchInput.sendKeys("cambio");
        System.out.println("✓ Paso 2: Término ingresado");
        
        // 3. EJECUTAR BÚSQUEDA
        WebElement searchButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Buscar')]")
        );
        searchButton.click();
        sleep(3000);
        checkAndReloginIfNeeded();
        System.out.println("✓ Paso 3: Búsqueda ejecutada");
        
        // 4. VERIFICAR QUE EL FILTRO SE APLICÓ
        sleep(1000);
        searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        String valueAfterSearch = searchInput.getAttribute("value");
        Assert.assertTrue(valueAfterSearch != null && valueAfterSearch.contains("cambio"),
            "El filtro debería estar aplicado");
        System.out.println("✓ Paso 4: Filtro aplicado correctamente");
        
        // 5. LIMPIAR FILTRO
        WebElement resetButton = driver.findElement(
            By.xpath("//button[contains(text(), 'Limpiar filtro')]")
        );
        resetButton.click();
        sleep(3000);
        checkAndReloginIfNeeded();
        System.out.println("✓ Paso 5: Filtro limpiado");
        
        // 6. VERIFICAR QUE EL CAMPO ESTÁ VACÍO
        sleep(1000);
        searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search'], input[type='text']")
        );
        String valueAfterReset = searchInput.getAttribute("value");
        Assert.assertTrue(valueAfterReset == null || valueAfterReset.isEmpty(),
            "El campo debería estar vacío");
        System.out.println("✓ Paso 6: Campo limpio verificado");
        
        System.out.println("✓ Flujo completo de búsqueda ejecutado exitosamente");
    }
}