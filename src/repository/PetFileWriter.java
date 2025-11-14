package repository;

import model.Pet;

import java.io.*;
import java.util.*;

public class PetFileWriter {

    public static void appendPetToCSV(String filePath, Pet pet) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, true))) {
            bw.write(formatPet(pet));
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error writing pet to CSV: " + e.getMessage());
        }
    }

    public static void deletePetFromCSV(String filePath, int petId) {
        List<String> updatedLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (!parts[0].equals(String.valueOf(petId))) {
                    updatedLines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading pet CSV: " + e.getMessage());
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : updatedLines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing pet CSV: " + e.getMessage());
        }
    }

    public static String formatPet(Pet pet) {
        return pet.getId() + "," + pet.getName() + "," + pet.getSpecies() + "," +
                pet.getAge() + "," + pet.getStatus();
    }
}
