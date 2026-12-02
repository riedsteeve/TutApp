package com.example.tutapp.config;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class DriverFactory {

    public static WebDriver createDriver() {
        if (!"firefox".equalsIgnoreCase(Config.BROWSER)) {
            throw new IllegalArgumentException("Navigateur non pris en charge : " + Config.BROWSER);
        }
        return new FirefoxDriver();
    }
}
