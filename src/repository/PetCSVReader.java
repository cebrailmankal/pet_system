package repository;

import model.Pet;

import java.io.*;
import java.util.*;

public class PetCSVReader {

    public static Map<Integer, Pet> loadPetsFromCSV(String filePath) {
        Map<Integer, Pet> petMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // Başlık atla

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 5) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String species = parts[2];
                    int age = Integer.parseInt(parts[3]);
                    String status = parts[4];

                    Pet pet = new Pet(id, name, species, age, status, null);
                    petMap.put(id, pet);
                }
            }

        } catch (IOException e) {
            System.err.println("domain.Pet CSV okuma hatası: " + e.getMessage());
        }

        return petMap;
    }
}
