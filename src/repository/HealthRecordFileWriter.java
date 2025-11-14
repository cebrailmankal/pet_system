package repository;

import model.HealthRecord;

import java.io.*;
import java.util.*;

public class HealthRecordFileWriter {

    public static void addRecordToCSV(String filePath, int petId, HealthRecord newRecord) {
        List<String> updatedLines = new ArrayList<>();
        boolean found = false;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.startsWith(String.valueOf(petId) + ";")) {
                    line += ";" + formatRecord(newRecord);
                    found = true;
                }
                updatedLines.add(line);
            }

            if (!found) {
                // Eğer pet yoksa yeni satır olarak ekle
                updatedLines.add(petId + ";" + formatRecord(newRecord));
            }

        } catch (IOException e) {
            System.err.println("Read error: " + e.getMessage());
            return;
        }

        writeLines(filePath, updatedLines);
    }

    public static void updateLatestRecordInCSV(String filePath, int petId, HealthRecord updatedRecord) {
        List<String> updatedLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.startsWith(String.valueOf(petId) + ";")) {
                    String[] parts = line.split(";");
                    if (parts.length > 1) {
                        parts[parts.length - 1] = formatRecord(updatedRecord);
                        line = String.join(";", parts);
                    }
                }
                updatedLines.add(line);
            }

        } catch (IOException e) {
            System.err.println("Read error: " + e.getMessage());
            return;
        }

        writeLines(filePath, updatedLines);
    }

    private static String formatRecord(HealthRecord record) {
        return record.getDate() + "," + record.getDescription() + "," + record.getVetName();
    }

    private static void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Write error: " + e.getMessage());
        }
    }
}
