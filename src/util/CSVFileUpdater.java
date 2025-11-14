package util;

import model.Pet;
import model.PetOwner;

import java.io.*;
import java.util.*;

public class CSVFileUpdater {
    public static void removeHealthRecordForPet(String healthCSVPath, PetOwner petOwner, int petId) {
        List<String> updatedLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(healthCSVPath))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (!line.startsWith(petId + ";")) {
                    updatedLines.add(line);  // sadece bu pet'e ait olmayanları tut
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading health CSV: " + e.getMessage());
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(healthCSVPath))) {
            for (String l : updatedLines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing health CSV: " + e.getMessage());
        }
    }

    public static void removeUserAndTheirPets(String userCSVPath, String petCSVPath, PetOwner owner,
                                              Map<Integer, Pet> petMap) {

        // 1. user_data.csv dosyasından ilgili kullanıcı satırını çıkar
        List<String> updatedUserLines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(userCSVPath))) {
            String header = br.readLine();
            updatedUserLines.add(header);
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.contains(owner.getEmail())) {
                    updatedUserLines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading user CSV: " + e.getMessage());
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(userCSVPath))) {
            for (String line : updatedUserLines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing user CSV: " + e.getMessage());
            return;
        }

        // 2. Kullanıcının sahip olduğu her pet’i sistemden sil (domain.PetOwner sınıfındaki deletePet fonksiyonunu kullan)
        List<Pet> petsToDelete = new ArrayList<>(owner.getOwnedPets());
        for (Pet pet : petsToDelete) {
            owner.deletePet(pet.getId(), petMap, petCSVPath);
        }

        System.out.println("domain.User and their associated pets have been removed.");
    }
    public static void transferPetOwnershipInUserCSV(
            String userCSVPath,
            PetOwner oldOwner,
            PetOwner newOwner,
            int petId
    ) {
        List<String> updatedLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(userCSVPath))) {
            String header = br.readLine();
            updatedLines.add(header);

            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(oldOwner.getName() + ",")) {
                    // eski owner'dan petId çıkar
                    String[] parts = line.split(";", 2);
                    String userInfo = parts[0];
                    String[] ids = parts.length > 1 ? parts[1].split(",") : new String[0];

                    StringBuilder newPetIds = new StringBuilder();
                    for (String id : ids) {
                        if (!id.equals(String.valueOf(petId))) {
                            if (!newPetIds.isEmpty()) newPetIds.append(",");
                            newPetIds.append(id);
                        }
                    }

                    updatedLines.add(userInfo + (newPetIds.length() > 0 ? ";" + newPetIds : ""));
                } else if (line.startsWith(newOwner.getName() + ",")) {
                    // yeni owner'a petId ekle
                    String[] parts = line.split(";", 2);
                    String userInfo = parts[0];
                    String currentPets = parts.length > 1 ? parts[1] : "";

                    if (!currentPets.contains(String.valueOf(petId))) {
                        if (!currentPets.isEmpty()) currentPets += ",";
                        currentPets += petId;
                    }

                    updatedLines.add(userInfo + ";" + currentPets);
                } else {
                    updatedLines.add(line); // diğer satırları aynen yaz
                }
            }

        } catch (IOException e) {
            System.err.println("Error updating user CSV: " + e.getMessage());
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(userCSVPath))) {
            for (String updated : updatedLines) {
                bw.write(updated);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing updated user CSV: " + e.getMessage());
        }
    }

    public static void removePetIdFromUserCSV(String userCSVPath, PetOwner owner, int petId) {
        List<String> updatedLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(userCSVPath))) {
            String header = br.readLine();
            updatedLines.add(header);

            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(owner.getName() + ",")) {
                    String[] parts = line.split(";", 2);
                    String userInfo = parts[0];
                    String[] ids = parts.length > 1 ? parts[1].split(",") : new String[0];

                    StringBuilder newPetIds = new StringBuilder();
                    for (String id : ids) {
                        if (!id.equals(String.valueOf(petId))) {
                            if (!newPetIds.isEmpty()) newPetIds.append(",");
                            newPetIds.append(id);
                        }
                    }

                    updatedLines.add(userInfo + (newPetIds.length() > 0 ? ";" + newPetIds : ""));
                } else {
                    updatedLines.add(line);
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading user CSV: " + e.getMessage());
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(userCSVPath))) {
            for (String line : updatedLines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing user CSV: " + e.getMessage());
        }
    }

    public static void removePendingRequestsForPet(String requestCSVPath, int petId) {
        List<String> updatedLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(requestCSVPath))) {
            String header = br.readLine();
            updatedLines.add(header); // Başlık satırını tut

            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    continue; // Satır hatalıysa atla
                }

                int currentPetId = Integer.parseInt(parts[0].trim());
                String status = parts[2].trim();

                // Eğer bu satır silinecekse: petId eşleşmeli ve status PENDING olmalı
                if (currentPetId == petId && status.equalsIgnoreCase("PENDING")) {
                    continue; // bu satırı yazma
                }

                updatedLines.add(line);
            }

        } catch (IOException e) {
            System.err.println("Error reading adoption request CSV: " + e.getMessage());
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(requestCSVPath))) {
            for (String l : updatedLines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing adoption request CSV: " + e.getMessage());
        }
    }




}
