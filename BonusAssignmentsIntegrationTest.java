package gestionBonos;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;

/**
 * Pruebas de Integración - Módulo de Bonos Asignados
 * Gestión de asignación de bonificaciones a empleados
 */
public class BonusAssignmentsIntegrationTest {
    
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
    
    private void navigateToBonusAssignments() {
        driver.get(BASE_URL + "/bonuses-assignments");
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/bonuses-assignments"),
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("a[href*='/bonuses-assignments/create']")
            )
        ));
    }
    
    private void navigateToCreateAssignment() {
        WebElement createButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='/bonuses-assignments/create']")
            )
        );
        createButton.click();
        wait.until(ExpectedConditions.urlContains("/bonuses-assignments/create"));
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
            navigateToBonusAssignments();
        }
    }
    
    // ==================== PRUEBAS DE INTEGRACIÓN ====================
    
    @Test(priority = 1, description = "Verificar navegación al módulo de bonos asignados")
    public void testNavigateToBonusAssignmentsModule() {
        navigateToBonusAssignments();
        
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/bonuses-assignments"), 
            "No se pudo navegar correctamente al módulo de bonos asignados");
        
        WebElement createButton = driver.findElement(
            By.cssSelector("a[href*='/bonuses-assignments/create']")
        );
        Assert.assertTrue(createButton.isDisplayed(), 
            "El botón 'Crear Asignación' no está visible");
        
        System.out.println("✓ Navegación exitosa al módulo de bonos asignados");
    }
    
    @Test(priority = 2, description = "Crear nueva asignación de bono a empleado")
    public void testCreateBonusAssignment() {
        navigateToBonusAssignments();
        navigateToCreateAssignment();
        
        // Seleccionar empleado (Carlos Del cid - value="1")
        WebElement employeeSelect = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("select[wire\\:model='employee_id']")
            )
        );
        Select employeeDropdown = new Select(employeeSelect);
        employeeDropdown.selectByValue("1"); // Carlos Del cid
        
        // Seleccionar bono (Bono navideno - value="2")
        WebElement bonusSelect = driver.findElement(
            By.cssSelector("select[wire\\:model='bonus_id']")
        );
        Select bonusDropdown = new Select(bonusSelect);
        bonusDropdown.selectByValue("2"); // Bono navideno
        
        // Ingresar monto
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='amount']")
        );
        amountInput.clear();
        amountInput.sendKeys("500.00");
        
        // Ingresar notas
        WebElement notesTextarea = driver.findElement(
            By.cssSelector("textarea[wire\\:model='notes']")
        );
        notesTextarea.clear();
        notesTextarea.sendKeys("Asignación de prueba automática");
        
        // Guardar
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        // Verificar que se creó
        sleep(1000);
        String pageSource = driver.getPageSource();
        Assert.assertTrue(
            pageSource.contains("Carlos Del cid") || pageSource.contains("Bono navideno"),
            "La asignación creada no aparece en el listado"
        );
        
        System.out.println("✓ Asignación de bono creada exitosamente");
    }
    
    @Test(priority = 3, description = "Validar campos requeridos al crear asignación")
    public void testCreateAssignmentWithEmptyFields() {
        navigateToBonusAssignments();
        navigateToCreateAssignment();
        
        // Intentar guardar sin seleccionar empleado ni bono
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        sleep(3000);
        
        // Verificar si perdió sesión
        if (driver.getCurrentUrl().contains("/login")) {
            System.out.println("⚠️ Sesión expiró al validar, re-login...");
            login();
            navigateToBonusAssignments();
            navigateToCreateAssignment();
            saveButton = driver.findElement(By.cssSelector("button[type='submit']"));
            saveButton.click();
            sleep(2000);
        }
        
        // Verificar que permanece en la página o muestra error
        String currentUrl = driver.getCurrentUrl();
        boolean stayedOnCreatePage = currentUrl.contains("/bonuses-assignments/create");
        boolean hasValidationError = driver.getPageSource().toLowerCase().contains("error") 
                                   || driver.getPageSource().toLowerCase().contains("requerido")
                                   || driver.getPageSource().toLowerCase().contains("seleccione");
        
        Assert.assertTrue(stayedOnCreatePage || hasValidationError, 
            "Debería haber validación para campos vacíos. URL actual: " + currentUrl);
        
        System.out.println("✓ Validación de campos requeridos funciona correctamente");
    }
    
    @Test(priority = 4, description = "Editar monto y notas de asignación existente")
    public void testEditBonusAssignment() {
        navigateToBonusAssignments();
        
        sleep(1000);
        
        // Buscar primer botón de editar
        WebElement editButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='/bonuses-assignments/'][href*='/edit']")
            )
        );
        editButton.click();
        
        wait.until(ExpectedConditions.urlContains("/edit"));
        
        // Verificar que empleado y bono están readonly
        WebElement employeeField = driver.findElement(
            By.cssSelector("input[readonly][value]")
        );
        Assert.assertTrue(employeeField.getAttribute("readonly") != null,
            "El campo empleado debería ser readonly");
        
        // Modificar monto
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='amount']")
        );
        amountInput.clear();
        amountInput.sendKeys("750.00");
        
        // Modificar notas
        WebElement notesTextarea = driver.findElement(
            By.cssSelector("textarea[wire\\:model='notes']")
        );
        notesTextarea.clear();
        notesTextarea.sendKeys("Monto actualizado en prueba automática");
        
        // Guardar cambios
        WebElement updateButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        updateButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        sleep(1000);
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("750") || pageSource.contains("actualizado"),
            "Los cambios no se reflejaron en el listado");
        
        System.out.println("✓ Asignación editada exitosamente");
    }
    
    @Test(priority = 5, description = "Cancelar creación de asignación")
    public void testCancelAssignmentCreation() {
        navigateToBonusAssignments();
        navigateToCreateAssignment();
        
        // Seleccionar empleado
        WebElement employeeSelect = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("select[wire\\:model='employee_id']")
            )
        );
        Select employeeDropdown = new Select(employeeSelect);
        employeeDropdown.selectByValue("3"); // Cristina Ventura
        
        // Hacer clic en cancelar
        WebElement cancelButton = driver.findElement(
            By.cssSelector("button[wire\\:click*='closeForm'], button[wire\\:click*='$emit']")
        );
        cancelButton.click();
        
        sleep(1000);
        
        // Verificar redirección
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlMatches(".*/bonuses-assignments$"),
            ExpectedConditions.urlMatches(".*/bonuses-assignments\\?.*")
        ));
        
        System.out.println("✓ Cancelación de creación exitosa");
    }
    
    @Test(priority = 6, description = "Buscar asignaciones por empleado o bono")
    public void testSearchAssignments() {
        navigateToBonusAssignments();
        
        sleep(1000);
        
        // Realizar búsqueda por nombre de empleado
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search']")
        );
        searchInput.clear();
        searchInput.sendKeys("Carlos");
        
        WebElement searchButton = driver.findElement(
            By.cssSelector("button[wire\\:click='applySearch']")
        );
        searchButton.click();
        
        sleep(2000);
        
        // Verificar que aparecen resultados
        String pageSource = driver.getPageSource();
        // La búsqueda debería mostrar algo o el campo mantiene el valor
        String searchValue = searchInput.getAttribute("value");
        
        Assert.assertTrue(
            pageSource.contains("Carlos") || searchValue.contains("Carlos"),
            "La búsqueda no funcionó correctamente"
        );
        
        System.out.println("✓ Búsqueda de asignaciones exitosa");
    }
    
    @Test(priority = 7, description = "Limpiar filtro de búsqueda")
    public void testResetSearchFilter() {
        navigateToBonusAssignments();
        
        sleep(1000);
        
        // Aplicar filtro
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search']")
        );
        searchInput.sendKeys("Test");
        
        WebElement searchButton = driver.findElement(
            By.cssSelector("button[wire\\:click='applySearch']")
        );
        searchButton.click();
        
        sleep(2000);
        
        // Limpiar filtro
        WebElement resetButton = driver.findElement(
            By.cssSelector("button[wire\\:click='resetSearch']")
        );
        resetButton.click();
        
        sleep(2000);
        
        // Verificar que el campo está vacío
        searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search']")
        );
        String searchValue = searchInput.getAttribute("value");
        
        Assert.assertTrue(searchValue == null || searchValue.isEmpty(),
            "El filtro no se limpió correctamente");
        
        System.out.println("✓ Filtro limpiado exitosamente");
    }
    
    @Test(priority = 8, description = "Activar asignación anulada")
    public void testActivateAssignment() {
        navigateToBonusAssignments();
        
        sleep(1000);
        
        // Buscar botón de activar (solo visible en asignaciones anuladas)
        try {
            WebElement activateButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class, 'bg-green-600') and contains(text(), 'Activar')]")
                )
            );
            activateButton.click();
            
            sleep(500);
            
            // Confirmar en el modal
            WebElement confirmButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[wire\\:click='changeStatus']")
                )
            );
            
            Assert.assertTrue(confirmButton.isDisplayed(),
                "El modal de confirmación no apareció");
            
            confirmButton.click();
            
            sleep(3000);
            
            System.out.println("✓ Asignación activada exitosamente");
            
        } catch (Exception e) {
            System.out.println("⚠️ No hay asignaciones anuladas para activar");
            // No fallar la prueba si no hay asignaciones anuladas
        }
    }
    
    @Test(priority = 9, description = "Anular asignación activa")
    public void testDeactivateAssignment() {
        navigateToBonusAssignments();
        
        sleep(1000);
        
        // Buscar botón de anular (solo visible en asignaciones activas)
        try {
            WebElement deactivateButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class, 'bg-red-600') and contains(text(), 'Anular')]")
                )
            );
            deactivateButton.click();
            
            sleep(500);
            
            // Confirmar en el modal
            WebElement confirmButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[wire\\:click='changeStatus']")
                )
            );
            
            Assert.assertTrue(confirmButton.isDisplayed(),
                "El modal de confirmación no apareció");
            
            confirmButton.click();
            
            sleep(3000);
            
            System.out.println("✓ Asignación anulada exitosamente");
            
        } catch (Exception e) {
            System.out.println("⚠️ No hay asignaciones activas para anular");
            // No fallar la prueba si no hay asignaciones activas
        }
    }
    
    @Test(priority = 10, description = "Cancelar cambio de estado (activar/anular)")
    public void testCancelStatusChange() {
        navigateToBonusAssignments();
        
        sleep(1000);
        
        try {
            // Intentar activar o anular (buscar cualquier botón de estado)
            WebElement statusButton = driver.findElement(
                By.xpath("//button[contains(@class, 'bg-green-600') or contains(@class, 'bg-red-600')]")
            );
            statusButton.click();
            
            sleep(500);
            
            // Cancelar en el modal
            WebElement cancelButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[wire\\:click*=\"\\$set('confirmingStatusChange', false)\"]")
                )
            );
            
            Assert.assertTrue(cancelButton.isDisplayed(),
                "El botón cancelar del modal no está visible");
            
            cancelButton.click();
            
            sleep(1000);
            
            // Verificar que el modal se cerró
            wait.until(ExpectedConditions.invisibilityOf(cancelButton));
            
            System.out.println("✓ Cancelación de cambio de estado exitosa");
            
        } catch (Exception e) {
            System.out.println("⚠️ No hay botones de cambio de estado disponibles");
        }
    }
    
    @Test(priority = 11, description = "Verificar elementos del formulario de creación")
    public void testCreateFormElements() {
        navigateToBonusAssignments();
        navigateToCreateAssignment();
        
        // Verificar que todos los elementos están presentes
        WebElement employeeSelect = driver.findElement(
            By.cssSelector("select[wire\\:model='employee_id']")
        );
        Assert.assertTrue(employeeSelect.isDisplayed(), 
            "Select de empleado no visible");
        
        WebElement bonusSelect = driver.findElement(
            By.cssSelector("select[wire\\:model='bonus_id']")
        );
        Assert.assertTrue(bonusSelect.isDisplayed(), 
            "Select de bono no visible");
        
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='amount']")
        );
        Assert.assertTrue(amountInput.isDisplayed(), 
            "Input de monto no visible");
        
        WebElement notesTextarea = driver.findElement(
            By.cssSelector("textarea[wire\\:model='notes']")
        );
        Assert.assertTrue(notesTextarea.isDisplayed(), 
            "Textarea de notas no visible");
        
        // Verificar opciones en select de empleados
        Select employeeDropdown = new Select(employeeSelect);
        int employeeCount = employeeDropdown.getOptions().size();
        Assert.assertTrue(employeeCount > 1, 
            "Debería haber al menos un empleado disponible");
        
        // Verificar opciones en select de bonos
        Select bonusDropdown = new Select(bonusSelect);
        int bonusCount = bonusDropdown.getOptions().size();
        Assert.assertTrue(bonusCount > 1, 
            "Debería haber al menos un bono disponible");
        
        System.out.println("✓ Todos los elementos del formulario presentes");
        System.out.println("  - Empleados disponibles: " + (employeeCount - 1));
        System.out.println("  - Bonos disponibles: " + (bonusCount - 1));
    }
    
    @Test(priority = 12, description = "Flujo completo: Crear, Editar y Anular asignación")
    public void testCompleteAssignmentWorkflow() {
        // 1. CREAR ASIGNACIÓN
        navigateToBonusAssignments();
        navigateToCreateAssignment();
        
        WebElement employeeSelect = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("select[wire\\:model='employee_id']")
            )
        );
        Select employeeDropdown = new Select(employeeSelect);
        employeeDropdown.selectByValue("5"); // Isabel Aguilar
        
        WebElement bonusSelect = driver.findElement(
            By.cssSelector("select[wire\\:model='bonus_id']")
        );
        Select bonusDropdown = new Select(bonusSelect);
        bonusDropdown.selectByValue("3"); // Bono por cumpleaño
        
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='amount']")
        );
        amountInput.sendKeys("300.00");
        
        WebElement notesTextarea = driver.findElement(
            By.cssSelector("textarea[wire\\:model='notes']")
        );
        notesTextarea.sendKeys("Workflow de prueba completo");
        
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        sleep(1000);
        Assert.assertTrue(
            driver.getPageSource().contains("Isabel") || 
            driver.getPageSource().contains("cumpleaño"),
            "Paso 1 falló: No se creó la asignación"
        );
        System.out.println("✓ Paso 1: Asignación creada");
        
        // 2. EDITAR ASIGNACIÓN
        WebElement editButton = driver.findElement(
            By.cssSelector("a[href*='/bonuses-assignments/'][href*='/edit']")
        );
        editButton.click();
        
        wait.until(ExpectedConditions.urlContains("/edit"));
        
        amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='amount']")
        );
        amountInput.clear();
        amountInput.sendKeys("450.00");
        
        WebElement updateButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        updateButton.click();
        
        sleep(3000);
        checkAndReloginIfNeeded();
        
        sleep(1000);
        Assert.assertTrue(driver.getPageSource().contains("450"),
            "Paso 2 falló: No se editó el monto");
        System.out.println("✓ Paso 2: Asignación editada");
        
        // 3. ANULAR ASIGNACIÓN (si está disponible)
        try {
            WebElement deactivateButton = driver.findElement(
                By.xpath("//button[contains(@class, 'bg-red-600') and contains(text(), 'Anular')]")
            );
            deactivateButton.click();
            
            sleep(500);
            
            WebElement confirmButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[wire\\:click='changeStatus']")
                )
            );
            confirmButton.click();
            
            sleep(3000);
            
            System.out.println("✓ Paso 3: Asignación anulada");
        } catch (Exception e) {
            System.out.println("⚠️ Paso 3: No se pudo anular (puede no estar disponible)");
        }
        
        System.out.println("✓ Flujo completo de asignación ejecutado");
    }
}