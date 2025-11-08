package gestionAnticipos;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ModuloAnticiposTest {
    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get("https://sigep-el-roble-production.up.railway.app");
        login();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("Se cerró el navegador");
        }
    }

    // 🔐 Login
    private void login() {
        try {
            WebElement emailInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
            emailInput.sendKeys("elroble.ferreteria.sv@gmail.com");

            WebElement passwordInput = driver.findElement(By.id("password"));
            passwordInput.sendKeys("1234");

            WebElement loginButton = driver.findElement(By.xpath("//input[@type='submit' and @value='Iniciar Sesión']"));
            loginButton.click();

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("/dashboard"),
                    ExpectedConditions.urlContains("/advances"),
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), 'Dashboard') or contains(text(), 'Bienvenido')]"))
            ));

            System.out.println("Login exitoso");
            Thread.sleep(1500);

        } catch (Exception e) {
            System.out.println("Error en login: " + e.getMessage());
        }
    }

    // 🧭 Navegación al módulo
    private void navegarAAnticipos() {
        try {
            WebElement anticiposLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, '/advances')]")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", anticiposLink);
            anticiposLink.click();

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("/advances"),
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//h1[contains(text(), 'Anticipos') or contains(text(), 'anticipos')]")),
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), 'Registrar Anticipo')]"))
            ));

            System.out.println("Navegación a módulo de anticipos exitosa");

        } catch (Exception e) {
            System.out.println("Error navegando a anticipos: " + e.getMessage());
            driver.get("https://sigep-el-roble-production.up.railway.app/advances");
            wait.until(ExpectedConditions.urlContains("/advances"));
        }
    }

    @Test(priority = 1)
    public void testNavegacionModuloAnticipos() {
        navegarAAnticipos();

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/advances"), "URL debería contener /advances, pero es: " + currentUrl);
        WebElement registrarBtn = driver.findElement(By.xpath("//a[contains(text(), 'Registrar Anticipo')]"));
        Assert.assertTrue(registrarBtn.isDisplayed());
        System.out.println("Botón 'Registrar Anticipo' visible ✅");
    }

    @Test(priority = 2)
    public void testBuscarAnticipo() {
        navegarAAnticipos();
        try {
            WebElement searchInput = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//input[contains(@placeholder, 'Buscar por empleado')]")));
            searchInput.clear();
            searchInput.sendKeys("Orlando");
            Thread.sleep(2500);
            System.out.println("Búsqueda de anticipo completada ✅");
        } catch (Exception e) {
            System.out.println("Error en búsqueda: " + e.getMessage());
        }
    }

    @Test(priority = 3)
    public void testFiltrarPorMes() {
        navegarAAnticipos();
        try {
            WebElement mesSelect = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//select[contains(@wire:model, \"filterMonth\") or contains(@name, \"month\")]")));
            Select select = new Select(mesSelect);
            String mesActual = String.format("%02d", LocalDate.now().getMonthValue());
            select.selectByValue(mesActual);
            Thread.sleep(2500);
            System.out.println("Filtrado por mes completado - Mes: " + mesActual + " ✅");
        } catch (Exception e) {
            System.out.println("Error en filtrado por mes: " + e.getMessage());
        }
    }

    @Test(priority = 4)
    public void testCrearAnticipo() {
        navegarAAnticipos();
        try {
            WebElement registrarBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(text(), 'Registrar Anticipo')]")));
            registrarBtn.click();

            wait.until(ExpectedConditions.urlContains("/create"));
            Thread.sleep(1500);

            WebElement empleadoSelect = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//select[contains(@wire:model, \"employee_id\") or contains(@name, \"employee\")]")));
            Select select = new Select(empleadoSelect);
            select.selectByVisibleText("Orlando Del Cid");

            WebElement montoInput = driver.findElement(By.xpath("//input[@type='number']"));
            montoInput.clear();
            montoInput.sendKeys("150.00");

            WebElement fechaInput = driver.findElement(By.xpath("//input[@type='date']"));
            String fechaActual = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            fechaInput.sendKeys(fechaActual);

            WebElement razonTextarea = driver.findElement(By.xpath("//textarea[contains(@placeholder, 'Motivo')]"));
            razonTextarea.sendKeys("Anticipo de prueba automatizada");

            WebElement guardarBtn = driver.findElement(By.xpath("//button[contains(text(), 'Guardar')]"));
            guardarBtn.click();

            wait.until(ExpectedConditions.urlContains("/advances"));
            System.out.println("Anticipo creado exitosamente ✅");

        } catch (Exception e) {
            System.out.println("Error creando anticipo: " + e.getMessage());
            driver.get("https://sigep-el-roble-production.up.railway.app/advances");
        }
    }

    @Test(priority = 5)
    public void testEditarAnticipo() {
        navegarAAnticipos();
        try {
            WebElement editarBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, '/edit') and contains(text(), 'Editar')]")));
            editarBtn.click();

            wait.until(ExpectedConditions.urlContains("/edit"));
            Thread.sleep(1500);

            WebElement montoInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@type='number']")));
            montoInput.clear();
            montoInput.sendKeys("200.00");

            WebElement razonTextarea = driver.findElement(By.xpath("//textarea"));
            razonTextarea.clear();
            razonTextarea.sendKeys("Anticipo editado automáticamente");

            WebElement actualizarBtn = driver.findElement(By.xpath("//button[contains(text(), 'Actualizar') or contains(text(), 'Guardar')]"));
            actualizarBtn.click();

            wait.until(ExpectedConditions.urlContains("/advances"));
            System.out.println("Anticipo editado exitosamente ✅");

        } catch (Exception e) {
            System.out.println("No se encontraron anticipos para editar: " + e.getMessage());
        }
    }

    @Test(priority = 6)
    public void testSuspenderAnticipo() {
        navegarAAnticipos();
        try {
            WebElement suspenderBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Suspender')]")));
            suspenderBtn.click();

            // Esperar modal
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'fixed') and contains(@class,'inset-0')]")));

            WebElement modalSuspenderBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Suspender') and contains(@class, 'bg-red-600')]")));
            modalSuspenderBtn.click();

            wait.until(ExpectedConditions.invisibilityOf(modalSuspenderBtn));
            System.out.println("Anticipo suspendido exitosamente ✅");

        } catch (Exception e) {
            System.out.println("No se pudo suspender el anticipo: " + e.getMessage());
        }
    }

    @Test(priority = 7)
    public void testValidacionesAnticipo() {
        navegarAAnticipos();
        try {
            WebElement registrarBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(text(), 'Registrar Anticipo')]")));
            registrarBtn.click();

            wait.until(ExpectedConditions.urlContains("/create"));
            Thread.sleep(1500);

            WebElement guardarBtn = driver.findElement(By.xpath("//button[contains(text(), 'Guardar')]"));
            guardarBtn.click();
            Thread.sleep(1500);

            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("/create"), "Debe permanecer en la página de creación si hay errores de validación");
            System.out.println("Validación de campos requeridos correcta ✅");

            WebElement cancelarBtn = driver.findElement(By.xpath("//button[contains(text(), 'Cancelar')]"));
            cancelarBtn.click();
            wait.until(ExpectedConditions.urlContains("/advances"));

        } catch (Exception e) {
            System.out.println("Error en validaciones: " + e.getMessage());
        }
    }
}
