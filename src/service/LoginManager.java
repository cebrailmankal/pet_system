package service;

import model.Admin;
import model.PetOwner;
import model.User;
import model.Veterinarian;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class LoginManager {

    public static User login(String email, String password, List<User> allUsers) {
        for (User user : allUsers) {
            if (user.getEmail().equalsIgnoreCase(email) && user.getPassword().equals(password)) {
                System.out.println("Login successful. Welcome " + user.getName() + "!");
                return user;
            }
        }
        System.out.println("Invalid email or password.");
        return null;
    }

    public static void logout(User user) {
        if (user != null) {
            System.out.println(user.getName() + " logged out successfully.");
        }
    }
    public static User register(Scanner scanner, List<User> allUsers, String userCSVPath) {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        System.out.print("Enter your password: ");
        String password = scanner.nextLine();

        // Email kontrolü
        for (User user : allUsers) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                System.out.println("An account with this email already exists.");
                return null;
            }
        }

        User newUser = null;
        if (email.endsWith("@petowner.com")) {
            newUser = new PetOwner(name, email, password);
        } else if (email.endsWith("@vet.com")) {
            newUser = new Veterinarian(name, email, password);
        } else if (email.endsWith("@admin.com")) {
            newUser = new Admin(name, email, password);
        } else {
            System.out.println("Invalid email domain. Use @petowner.com, @vet.com or @admin.com.");
            return null;
        }

        allUsers.add(newUser);

        // CSV'ye yaz
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(userCSVPath, true))) {
            String line = name + "," + email + "," + password + ";";
            if (newUser instanceof PetOwner) {
                line += ""; // Sahip olduğu hayvan yok
            }
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error writing new user to CSV: " + e.getMessage());
        }

        System.out.println("Registration successful. You are now logged in as " + name);
        return newUser;
    }

}
