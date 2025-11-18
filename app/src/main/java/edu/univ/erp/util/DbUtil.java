package edu.univ.erp.util;

import java.io.InputStream;
import java.util.Properties;

/**
 * This utility loads the config.properties file.
 * The other connection classes will use this to get credentials.
 */
public class DbUtil {

    private static Properties properties;

    static {
        try (InputStream input = DbUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            properties = new Properties();
            if (input == null) {
                System.out.println("Sorry, unable to find config.properties");
                // In a real app, you'd throw an exception
            }
            properties.load(input);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Gets a property value by its key from config.properties.
     * @param key The property key (e.g., "auth.db.url")
     * @return The property value
     */
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}