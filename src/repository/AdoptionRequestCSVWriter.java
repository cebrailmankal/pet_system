package repository;

import model.AdoptionRequest;

import java.io.*;
import java.util.*;

public class AdoptionRequestCSVWriter {

    public static void saveAllRequests(String filePath, List<AdoptionRequest> requestList) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("petId,requesterEmail,status");
            bw.newLine();

            for (AdoptionRequest req : requestList) {
                String line = req.getPet().getId() + "," +
                        req.getRequester().getEmail() + "," +
                        req.getStatus().toString();
                bw.write(line);
                bw.newLine();
            }

        } catch (IOException e) {
            System.err.println("Error writing adoption requests to CSV: " + e.getMessage());
        }
    }
}
