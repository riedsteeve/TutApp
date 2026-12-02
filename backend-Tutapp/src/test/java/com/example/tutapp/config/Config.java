package com.example.tutapp.config;

public class Config {
    public static final String BASE_URL =
            System.getProperty("baseUrl", "http://localhost:4200");

    public static final String BROWSER =
            System.getProperty("browser", "firefox");
}
