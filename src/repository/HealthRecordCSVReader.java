package repository;

import model.HealthRecord;
import model.Pet;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;

public class HealthRecordCSVReader {

    public static void loadHealthRecords(String filePath, Map<Integer, Pet> petMap) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                int petId = Integer.parseInt(parts[0]);

                Pet pet = petMap.get(petId);
                if (pet == null) {
                    System.out.println("domain.Pet with ID " + petId + " not found in system. Skipping.");
                    continue;
                }

                for (int i = 1; i < parts.length; i++) {
                    String[] recordParts = parts[i].split(",");
                    if (recordParts.length == 3) {
                        String date = recordParts[0];
                        String description = recordParts[1];
                        String vetName = recordParts[2];

                        HealthRecord record = new HealthRecord(date, description, vetName);
                        pet.addHealthRecord(record);
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading health records CSV: " + e.getMessage());
        }
    }
}
