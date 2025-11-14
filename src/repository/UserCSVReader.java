package repository;

import model.*;

import java.io.*;
import java.util.*;

public class UserCSVReader {

    public static List<User> loadUsers(String filePath, Map<Integer, Pet> petMap) {
        List<User> users = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // başlık atla

            while ((line = br.readLine()) != null) {
                String[] userParts = line.split(";", 2); // kullanıcı bilgisi ve pet ID'leri

                String[] basicInfo = userParts[0].split(",");
                String name = basicInfo[0];
                String email = basicInfo[1];
                String password = basicInfo[2];

                if (email.endsWith("@vet.com")) {
                    users.add(new Veterinarian(name, email, password));
                } else if (email.endsWith("@admin.com")) {
                    users.add(new Admin(name, email, password));
                } else if (email.endsWith("@petowner.com")) {
                    PetOwner owner = new PetOwner(name, email, password);

                    // petleri yükle
                    if (userParts.length > 1) {
                        String[] petIds = userParts[1].split(",");
                        for (String pidStr : petIds) {
                            if (!pidStr.trim().isEmpty()) {


                                int pid = Integer.parseInt(pidStr);
                                Pet pet = petMap.get(pid);

                                if (pet != null) {
                                    pet.setOwner(owner);
                                    owner.getOwnedPets().add(pet);
                                }
                            }
                        }
                    }

                    users.add(owner);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading user CSV: " + e.getMessage());
        }

        return users;
    }
}
