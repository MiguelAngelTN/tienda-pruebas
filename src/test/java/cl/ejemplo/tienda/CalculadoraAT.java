package cl.ejemplo.tienda;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** PRUEBAS DE ACEPTACIÓN: flujo de usuario en navegador contra el ambiente desplegado. */
class CalculadoraAT {

    private static WebDriver driver;
    private static final String URL = System.getProperty("app.url", "http://localhost:8080");

    @BeforeAll
    static void abrirNavegador() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        driver = new ChromeDriver(o);
    }

    @AfterAll
    static void cerrar() { if (driver != null) driver.quit(); }

    @Test
    void usuarioCalculaPrecioConDescuento() {
        driver.get(URL);
        driver.findElement(By.id("monto")).clear();
        driver.findElement(By.id("monto")).sendKeys("100");
        driver.findElement(By.id("descuento")).clear();
        driver.findElement(By.id("descuento")).sendKeys("10");
        driver.findElement(By.id("calcular")).click();

        var res = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.textToBePresentInElementLocated(By.id("resultado"), "Total"));
        assertEquals(true, res);
        assertEquals("Total: 107.10", driver.findElement(By.id("resultado")).getText());
    }

    @Test
    void usuarioVeErrorConDescuentoInvalido() {
        driver.get(URL);
        driver.findElement(By.id("monto")).clear();
        driver.findElement(By.id("monto")).sendKeys("100");
        driver.findElement(By.id("descuento")).clear();
        driver.findElement(By.id("descuento")).sendKeys("500");
        driver.findElement(By.id("calcular")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.textToBePresentInElementLocated(By.id("resultado"), "Error"));
    }
}
