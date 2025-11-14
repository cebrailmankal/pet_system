import controller.AdminController;
import controller.PetOwnerController;
import controller.VetController;
import model.*;
import repository.AdoptionRequestCSVReader;
import repository.HealthRecordCSVReader;
import repository.PetCSVReader;
import repository.UserCSVReader;
import service.LoginManager;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. Verileri yükle
        Map<Integer, Pet> petMap = PetCSVReader.loadPetsFromCSV("repo/pet_data.csv");
        HealthRecordCSVReader.loadHealthRecords("repo/health_record.csv", petMap);
        List<User> allUsers = UserCSVReader.loadUsers("repo/user_data.csv", petMap);

        System.out.println("Welcome to Pet Adoption System");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.print("Choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // dummy newline

        User currentUser = null;

        if (choice == 1) {
            currentUser = LoginManager.register(scanner, allUsers, "repo/user_data.csv");
        } else if (choice == 2) {
            System.out.print("Enter email: ");
            String email = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            currentUser = LoginManager.login(email, password, allUsers);
        }

        if (currentUser == null) return;

        // 4. Kullanıcı tipine göre yönlendirme
        if (currentUser instanceof Veterinarian) {
            VetController.handle((Veterinarian) currentUser, petMap);
        } else if (currentUser instanceof PetOwner) {
            List<AdoptionRequest> requestList = AdoptionRequestCSVReader.loadRequests(
                    "repo/adoption_requests.csv", petMap, allUsers
            );
            PetOwnerController.handle((PetOwner) currentUser, petMap, requestList, "repo/pet_data.csv");
        } else if (currentUser instanceof Admin) {
            AdminController.handle((Admin) currentUser, allUsers, petMap,
                    "repo/user_data.csv", "repo/pet_data.csv");
        } else {
            System.out.println("Unknown user type.");
        }

        // 5. Çıkış
        LoginManager.logout(currentUser);
    }
}