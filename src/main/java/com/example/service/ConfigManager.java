package com.example.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Менеджер конфигурации для чтения параметров из файла
 */
public class ConfigManager {
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = ConfigManager.class.getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                System.out.println("⚠️ Файл config.properties не найден, используются значения по умолчанию");
                setDefaultProperties();
                return;
            }

            properties.load(input);
            System.out.println("✅ Конфигурация загружена из config.properties");

        } catch (IOException e) {
            System.out.println("❌ Ошибка загрузки конфигурации: " + e.getMessage());
            setDefaultProperties();
        }
    }

    private static void setDefaultProperties() {
        properties.setProperty("default.click.limit", "10");
        properties.setProperty("link.ttl.hours", "24");
        properties.setProperty("base.url", "clck.ru");
        properties.setProperty("short.code.length", "6");
    }

    public static int getDefaultClickLimit() {
        return Integer.parseInt(properties.getProperty("default.click.limit"));
    }

    public static int getLinkTtlHours() {
        return Integer.parseInt(properties.getProperty("link.ttl.hours"));
    }

    public static String getBaseUrl() {
        return properties.getProperty("base.url");
    }

    public static int getShortCodeLength() {
        return Integer.parseInt(properties.getProperty("short.code.length"));
    }
}