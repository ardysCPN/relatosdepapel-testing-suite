package com.relatosdepapel.testing.support;

import java.io.InputStream;
import java.util.Properties;

public class TestConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = TestConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                System.err.println("Unable to find application.properties");
            } else {
                properties.load(input);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static String getProperty(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public static String getEurekaUrl() {
        return getProperty("eureka.url");
    }

    public static String getGatewayUrl() {
        return getProperty("gateway.url");
    }

    public static String getCatalogueUrl() {
        return getProperty("catalogue.url");
    }

    public static String getOrdersUrl() {
        return getProperty("orders.url");
    }

    public static String getCataloguePath() {
        return getProperty("gateway.catalogue.path");
    }

    public static String getOrdersPath() {
        return getProperty("gateway.orders.path");
    }
    
    public static int getTimeout() {
        return Integer.parseInt(getProperty("test.default.timeout.ms"));
    }
}
