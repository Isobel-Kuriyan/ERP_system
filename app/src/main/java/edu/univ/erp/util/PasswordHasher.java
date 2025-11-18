package edu.univ.erp.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * A simple one-time tool to generate hashed passwords for your seed_data.sql file.
 *
 * HOW TO USE:
 * 1. Run this file using Gradle: ./gradlew run
 * 2. Copy the hashed strings from the console.
 * 3. Paste them into your 'seed_data.sql' file.
 * 4. Change your build.gradle's mainClass back to your main App.
 */
public class PasswordHasher {

    public static void main(String[] args) {
        // Define the passwords for your sample users
        String adminPassword = "adminpass";
        String instructorPassword = "instpass";
        String student1Password = "stupass1";
        String student2Password = "stupass2";

        // Generate the hashes
        String adminHash = BCrypt.hashpw(adminPassword, BCrypt.gensalt(12));
        String instructorHash = BCrypt.hashpw(instructorPassword, BCrypt.gensalt(12));
        String student1Hash = BCrypt.hashpw(student1Password, BCrypt.gensalt(12));
        String student2Hash = BCrypt.hashpw(student2Password, BCrypt.gensalt(12));

        // Print them to the console
        System.out.println("--- COPY THESE HASHES INTO YOUR seed_data.sql FILE ---");
        System.out.println("admin1 ('adminpass'):");
        System.out.println(adminHash);
        
        System.out.println("\ninst1 ('instpass'):");
        System.out.println(instructorHash);

        System.out.println("\nstu1 ('stupass1'):");
        System.out.println(student1Hash);

        System.out.println("\nstu2 ('stupass2'):");
        System.out.println(student2Hash);
        System.out.println("-------------------------------------------------------");
    }
}