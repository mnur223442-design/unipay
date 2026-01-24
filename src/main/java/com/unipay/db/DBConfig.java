package com.unipay.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public class DBConfig {
    private static final Properties PROPS = new Properties();

    private DBConfig() {
    }

    public static void load(String fileName) throws IOException {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new FileNotFoundException("Missing config file name.");
        }
        File file = new File(fileName);
        if (file.exists()) {
            try (FileInputStream input = new FileInputStream(file)) {
                PROPS.load(input);
            }
            return;
        }
        try (InputStream input = DBConfig.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new FileNotFoundException("Config file not found: " + fileName);
            }
            PROPS.load(input);
        }
    }

    public static String getDbUrl() {
        return PROPS.getProperty("db.url");
    }

    public static String getDbUser() {
        return PROPS.getProperty("db.user");
    }

    public static String getDbPassword() {
        return PROPS.getProperty("db.password");
    }

    public static int getServerPort() {
        String value = PROPS.getProperty("server.port", "8080");
        return Integer.parseInt(value);
    }

    public static String getSmtpHost() {
        return PROPS.getProperty("smtp.host");
    }

    public static int getSmtpPort() {
        String value = PROPS.getProperty("smtp.port", "587");
        return Integer.parseInt(value);
    }

    public static String getSmtpUser() {
        return PROPS.getProperty("smtp.user");
    }

    public static String getSmtpPassword() {
        return PROPS.getProperty("smtp.password");
    }

    public static String getSmtpFrom() {
        return PROPS.getProperty("smtp.from");
    }

    public static boolean isSmtpTls() {
        return Boolean.parseBoolean(PROPS.getProperty("smtp.tls", "true"));
    }

    public static boolean isSmtpSsl() {
        return Boolean.parseBoolean(PROPS.getProperty("smtp.ssl", "false"));
    }

    public static String getAppBaseUrl() {
        return PROPS.getProperty("app.baseUrl", "http://localhost:8080");
    }

    public static double getPaymentDailyLimit() {
        String value = PROPS.getProperty("payment.dailyLimit", "50000");
        return Double.parseDouble(value);
    }

    public static double getPaymentMaxPerTransaction() {
        String value = PROPS.getProperty("payment.maxPerTransaction", "20000");
        return Double.parseDouble(value);
    }

    public static double getPaymentMonthlyLimit() {
        String value = PROPS.getProperty("payment.monthlyLimit", "150000");
        return Double.parseDouble(value);
    }

    public static double getPaymentCreditLimit() {
        String value = PROPS.getProperty("payment.creditLimit", "10000");
        return Double.parseDouble(value);
    }
}
