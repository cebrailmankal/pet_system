package repository;

import model.AdoptionRequest;
import model.Pet;
import model.PetOwner;
import model.User;

import java.io.*;
import java.util.*;

public class AdoptionRequestCSVReader {

    public static List<AdoptionRequest> loadRequests(String filePath, Map<Integer, Pet> petMap, List<User> allUsers) {
        List<AdoptionRequest> requestList = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // başlığı geç

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) continue;

                int petId = Integer.parseInt(parts[0]);
                String requesterEmail = parts[1];
                String statusStr = parts[2];

                Pet pet = petMap.get(petId);
                PetOwner requester = findPetOwnerByEmail(requesterEmail, allUsers);
                AdoptionRequest.Status status = AdoptionRequest.Status.valueOf(statusStr.toUpperCase());

                if (pet != null && requester != null) {
                    AdoptionRequest req = new AdoptionRequest(pet, requester);
                    req.setStatus(status);
                    requestList.add(req);
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading adoption request CSV: " + e.getMessage());
        }

        return requestList;
    }

    private static PetOwner findPetOwnerByEmail(String email, List<User> allUsers) {
        for (User user : allUsers) {
            if (user instanceof PetOwner && user.getEmail().equalsIgnoreCase(email)) {
                return (PetOwner) user;
            }
        }
        return null;
    }
}
