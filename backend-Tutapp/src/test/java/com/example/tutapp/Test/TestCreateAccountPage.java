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

public class TestCreateAccountPage {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = DriverFactory.createDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Ouvrir la page de création de compte avant chaque test
        driver.get(Config.BASE_URL + "/CreateAccount");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("nom")));
    }

    public void createAccount(String nom, String prenom, String email, String mdp, String confirmMdp, String username) {
        driver.findElement(By.id("nom")).sendKeys(nom);
        driver.findElement(By.id("prenom")).sendKeys(prenom);
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("motDePasse")).sendKeys(mdp);
        driver.findElement(By.id("confmdp")).sendKeys(confirmMdp);
        driver.findElement(By.id("username")).sendKeys(username);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("create-account-btn"))).click();
    }

    @Test
    public void creationReussie() {
        // Un email différent à chaque lancement, sinon il serait déjà utilisé
        String email = "selenium" + System.currentTimeMillis() + "@example.com";
        createAccount("LE TEST", "Steeve", email, "motdepasse", "motdepasse", "RiedSteeve");

        wait.until(ExpectedConditions.urlToBe(Config.BASE_URL + "/acceuil"));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
