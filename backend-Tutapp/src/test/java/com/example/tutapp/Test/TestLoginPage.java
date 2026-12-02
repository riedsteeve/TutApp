package com.example.tutapp.Test;

import com.example.tutapp.config.Config;
import com.example.tutapp.config.DriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestLoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = DriverFactory.createDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Ouvrir la page de connexion avant chaque test
        driver.get(Config.BASE_URL + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));
    }

    public void login(String email, String password) {
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("login-btn"))).click();
    }

    @Test
    public void connexionReussie() {
        login("steeveTest@outlook.com", "steeveTstMdp");

        wait.until(ExpectedConditions.urlToBe(Config.BASE_URL + "/acceuil"));
    }

    @Test
    public void mauvaisMotDePasse() {
        login("steeveTest@outlook.com", "mauvaismotdepasse");

        String message = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[role=alert]"))).getText();

        assertTrue(message.startsWith("Email ou mot de passe incorrect"), message);
        assertEquals(Config.BASE_URL + "/login", driver.getCurrentUrl());
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
