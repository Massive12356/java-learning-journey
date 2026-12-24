
package com.group9.mealwise.utils;

public class PasswordTest {

    public static void main(String[] args) {

        String password = "Mealwise@123";

        String hashedPassword =
                PasswordUtil.hashPassword(password);

        System.out.println("Password hashed successfully!");

        System.out.println(
                "Correct password: " +
                        PasswordUtil.verifyPassword(password, hashedPassword)
        );

        System.out.println(
                "Wrong password: " +
                        PasswordUtil.verifyPassword("WrongPassword", hashedPassword)
        );
    }
}
