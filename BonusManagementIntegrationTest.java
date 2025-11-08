package gestionBonos;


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

public class BonusManagementIntegrationTest {
    
    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://sigep-el-roble-production.up.railway.app";
    private static final String EMAIL = "elroble.ferreteria.sv@gmail.com";
    private static final String PASSWORD = "1234";
    
    @BeforeClass
    public void setupClass() {
        // Configuración de ChromeDriver
        //System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
    }
    
    @BeforeMethod
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        // Login antes de cada prueba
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
            
            // Esperar a que desaparezca el formulario de login
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("email")));
            
            // Pequeña espera para asegurar que la sesión se establece
            sleep(1000);
            
            System.out.println("✓ Login exitoso");
        } catch (Exception e) {
            System.err.println("✗ Error en login: " + e.getMessage());
            throw e;
        }
    }
    
    private void navigateToBonuses() {
        driver.get(BASE_URL + "/bonuses");
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/bonuses"),
            ExpectedConditions.presenceOfElementLocated(By.cssSelector("a[href*='/bonuses/create']"))
        ));
    }
    
    private void navigateToCreateBonus() {
        WebElement createButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='/bonuses/create']")
            )
        );
        createButton.click();
        wait.until(ExpectedConditions.urlContains("/bonuses/create"));
    }
    
    private void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Sleep interrumpido: " + e.getMessage());
        }
    }
    
    // ==================== PRUEBAS DE INTEGRACIÓN ====================
    
    @Test(priority = 1, description = "Verificar navegación al módulo de bonos")
    public void testNavigateToBonusModule() {
        navigateToBonuses();
        
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/bonuses"), 
            "No se pudo navegar correctamente al módulo de bonos");
        
        // Verificar que el botón de crear esté presente
        WebElement createButton = driver.findElement(
            By.cssSelector("a[href*='/bonuses/create']")
        );
        Assert.assertTrue(createButton.isDisplayed(), 
            "El botón de crear bonificación no está visible");
    }
    
    @Test(priority = 2, description = "Crear un nuevo bono con todos los campos")
    public void testCreateBonusSuccessfully() {
        navigateToBonuses();
        navigateToCreateBonus();
        
        // Generar nombre único para evitar duplicados
        String bonusName = "Bono Test " + System.currentTimeMillis();
        
        // Llenar formulario
        WebElement nameInput = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[wire\\:model='name']")
            )
        );
        nameInput.clear();
        nameInput.sendKeys(bonusName);
        
        WebElement descriptionInput = driver.findElement(
            By.cssSelector("textarea[wire\\:model='description']")
        );
        descriptionInput.clear();
        descriptionInput.sendKeys("Descripción de prueba automática");
        
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='default_amount']")
        );
        amountInput.clear();
        amountInput.sendKeys("250.50");
        
        // Marcar checkbox de porcentaje
        WebElement percentageCheckbox = driver.findElement(
            By.id("is_percentage")
        );
        if (!percentageCheckbox.isSelected()) {
            percentageCheckbox.click();
        }
        
        // Marcar checkbox de aplicar a todos
        WebElement appliesToAllCheckbox = driver.findElement(
            By.id("applies_to_all")
        );
        if (!appliesToAllCheckbox.isSelected()) {
            appliesToAllCheckbox.click();
        }
        
        // Guardar
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        // Esperar a que Livewire procese y redirija
        sleep(3000);
        
        // Verificar si volvió al login (sesión expiró)
        if (driver.getCurrentUrl().contains("/login")) {
            System.out.println("⚠️ Sesión expiró después de guardar, re-login...");
            login();
            navigateToBonuses();
        }
        
        // Verificar que el bono creado aparezca en la lista
        sleep(1000);
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains(bonusName), 
            "El bono creado no aparece en la lista");
    }
    
    @Test(priority = 3, description = "Validar campos requeridos al crear bono")
    public void testCreateBonusWithEmptyFields() {
        navigateToBonuses();
        navigateToCreateBonus();
        
        // Intentar guardar sin llenar campos
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        sleep(1000);
        
        // Verificar que permanece en la página de creación
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/bonuses/create"), 
            "Debería permanecer en la página de creación al no llenar campos requeridos");
    }
    
    @Test(priority = 4, description = "Editar un bono existente")
    public void testEditBonusSuccessfully() {
        navigateToBonuses();
        
        // Buscar primer botón de editar
        WebElement editButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='/bonuses/'][href*='/edit']")
            )
        );
        editButton.click();
        
        wait.until(ExpectedConditions.urlContains("/edit"));
        
        // Modificar campos
        WebElement nameInput = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[wire\\:model='name']")
            )
        );
        String updatedName = "Bono Editado " + System.currentTimeMillis();
        nameInput.clear();
        nameInput.sendKeys(updatedName);
        
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='default_amount']")
        );
        amountInput.clear();
        amountInput.sendKeys("500.00");
        
        // Guardar cambios
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        // Esperar procesamiento
        sleep(2000);
        
        // Verificar redirección y actualización
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlMatches(".*/bonuses$"),
            ExpectedConditions.urlMatches(".*/bonuses\\?.*")
        ));
        
        sleep(1000);
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains(updatedName), 
            "El bono editado no se actualizó correctamente");
    }
    
    @Test(priority = 5, description = "Cancelar creación de bono")
    public void testCancelBonusCreation() {
        navigateToBonuses();
        navigateToCreateBonus();
        
        // Llenar algunos campos
        WebElement nameInput = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[wire\\:model='name']")
            )
        );
        nameInput.sendKeys("Bono que no se guardará");
        
        // Hacer clic en cancelar
        WebElement cancelButton = driver.findElement(
            By.cssSelector("button[wire\\:click='returnIndex']")
        );
        cancelButton.click();
        
        sleep(1000);
        
        // Verificar redirección a lista
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlMatches(".*/bonuses$"),
            ExpectedConditions.urlMatches(".*/bonuses\\?.*")
        ));
        
        // Verificar que el bono no se creó
        String pageSource = driver.getPageSource();
        Assert.assertFalse(pageSource.contains("Bono que no se guardará"), 
            "El bono cancelado no debería aparecer en la lista");
    }
    
    @Test(priority = 6, description = "Eliminar un bono con confirmación")
    public void testDeleteBonusWithConfirmation() {
        navigateToBonuses();
        
        // Contar bonos antes de eliminar
        sleep(1000);
        int initialBonusCount = driver.findElements(
            By.cssSelector("button[wire\\:click*='confirmDelete']")
        ).size();
        
        // Hacer clic en eliminar
        WebElement deleteButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[wire\\:click*='confirmDelete']")
            )
        );
        deleteButton.click();
        
        // Esperar modal de confirmación
        sleep(500);
        WebElement confirmButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[wire\\:click='deleteConfirmed']")
            )
        );
        
        // Verificar que el modal está visible
        Assert.assertTrue(confirmButton.isDisplayed(), 
            "El modal de confirmación no se mostró");
        
        // Confirmar eliminación
        confirmButton.click();
        
        // Esperar a que se actualice la página
        sleep(3000);
        
        // Verificar que se eliminó
        int finalBonusCount = driver.findElements(
            By.cssSelector("button[wire\\:click*='confirmDelete']")
        ).size();
        
        Assert.assertTrue(finalBonusCount < initialBonusCount, 
            "El bono no se eliminó correctamente");
    }
    
    @Test(priority = 7, description = "Cancelar eliminación de bono")
    public void testCancelBonusDeletion() {
        navigateToBonuses();
        
        // Contar bonos antes
        sleep(1000);
        int initialBonusCount = driver.findElements(
            By.cssSelector("button[wire\\:click*='confirmDelete']")
        ).size();
        
        // Hacer clic en eliminar
        WebElement deleteButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[wire\\:click*='confirmDelete']")
            )
        );
        deleteButton.click();
        
        // Esperar modal y cancelar
        sleep(500);
        WebElement cancelButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[wire\\:click*=\"\\$set('confirmingDeletion', false)\"]")
            )
        );
        cancelButton.click();
        
        // Esperar a que el modal desaparezca
        sleep(1000);
        
        // Verificar que no se eliminó
        int finalBonusCount = driver.findElements(
            By.cssSelector("button[wire\\:click*='confirmDelete']")
        ).size();
        
        Assert.assertEquals(finalBonusCount, initialBonusCount, 
            "No debería haberse eliminado ningún bono");
    }
    
    @Test(priority = 8, description = "Buscar bonos por nombre")
    public void testSearchBonusByName() {
        navigateToBonuses();
        
        // Crear un bono con nombre único primero
        navigateToCreateBonus();
        String uniqueBonusName = "Bono Búsqueda " + System.currentTimeMillis();
        
        WebElement nameInput = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[wire\\:model='name']")
            )
        );
        nameInput.sendKeys(uniqueBonusName);
        
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='default_amount']")
        );
        amountInput.sendKeys("100.00");
        
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        sleep(2000);
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlMatches(".*/bonuses$"),
            ExpectedConditions.urlMatches(".*/bonuses\\?.*")
        ));
        
        // Realizar búsqueda
        sleep(1000);
        WebElement searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search']")
        );
        searchInput.clear();
        searchInput.sendKeys(uniqueBonusName);
        
        WebElement searchButton = driver.findElement(
            By.cssSelector("button[wire\\:click='applySearch']")
        );
        searchButton.click();
        
        // Esperar resultados
        sleep(2000);
        
        // Verificar que aparece el bono buscado
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains(uniqueBonusName), 
            "La búsqueda no encontró el bono esperado");
    }
    
    @Test(priority = 9, description = "Limpiar filtro de búsqueda")
    public void testResetSearchFilter() {
        navigateToBonuses();
        
        sleep(1000);
        
        // Aplicar un filtro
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
        
        // Verificar que el input está vacío
        searchInput = driver.findElement(
            By.cssSelector("input[wire\\:model\\.defer='search']")
        );
        String searchValue = searchInput.getAttribute("value");
        
        Assert.assertTrue(searchValue == null || searchValue.isEmpty(), 
            "El filtro de búsqueda no se limpió correctamente");
    }
    
    @Test(priority = 10, description = "Flujo completo: Crear, Editar y Eliminar bono")
    public void testCompleteBonusWorkflow() {
        String bonusName = "Bono Workflow " + System.currentTimeMillis();
        
        // 1. CREAR
        navigateToBonuses();
        navigateToCreateBonus();
        
        WebElement nameInput = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[wire\\:model='name']")
            )
        );
        nameInput.sendKeys(bonusName);
        
        WebElement amountInput = driver.findElement(
            By.cssSelector("input[wire\\:model='default_amount']")
        );
        amountInput.sendKeys("300.00");
        
        WebElement saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        sleep(2000);
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlMatches(".*/bonuses$"),
            ExpectedConditions.urlMatches(".*/bonuses\\?.*")
        ));
        
        sleep(1000);
        Assert.assertTrue(driver.getPageSource().contains(bonusName), 
            "Paso 1 falló: No se creó el bono");
        
        // 2. EDITAR
        WebElement editButton = driver.findElement(
            By.cssSelector("a[href*='/bonuses/'][href*='/edit']")
        );
        editButton.click();
        
        wait.until(ExpectedConditions.urlContains("/edit"));
        
        String updatedName = bonusName + " EDITADO";
        nameInput = driver.findElement(
            By.cssSelector("input[wire\\:model='name']")
        );
        nameInput.clear();
        nameInput.sendKeys(updatedName);
        
        saveButton = driver.findElement(
            By.cssSelector("button[type='submit']")
        );
        saveButton.click();
        
        sleep(2000);
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlMatches(".*/bonuses$"),
            ExpectedConditions.urlMatches(".*/bonuses\\?.*")
        ));
        
        sleep(1000);
        Assert.assertTrue(driver.getPageSource().contains(updatedName), 
            "Paso 2 falló: No se editó el bono");
        
        // 3. ELIMINAR
        WebElement deleteButton = driver.findElement(
            By.cssSelector("button[wire\\:click*='confirmDelete']")
        );
        deleteButton.click();
        
        sleep(500);
        WebElement confirmButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[wire\\:click='deleteConfirmed']")
            )
        );
        confirmButton.click();
        
        sleep(3000);
        
        Assert.assertFalse(driver.getPageSource().contains(updatedName), 
            "Paso 3 falló: No se eliminó el bono");
    }
}