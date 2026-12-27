package tools;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class PopulationLogger {
    private final ArrayList<int[]> populationLog;
    private final float logInterval = 1.0f; // segundos simulados
    private float elapsed = 0f;

    public PopulationLogger() {
        this.populationLog = new ArrayList<>();
    }

    public void logPopulation(float dt, int vipers, int herons, int rats) {
        elapsed += dt;
        if (elapsed >= logInterval) {
            populationLog.add(new int[]{vipers, herons, rats});
            elapsed -= logInterval;
        }
    }

    public ArrayList<int[]> getPopulationLog() {
        return populationLog;
    }

    public void printLog() {
        System.out.println("Population Log:");
        for (int i = 0; i < populationLog.size(); i++) {
            int[] entry = populationLog.get(i);
            System.out.printf("Time: %d sec -> Vipers: %d; Birds: %d; Rats: %d%n",
                    (int) (i * logInterval), entry[0], entry[1], entry[2]);
        }
    }

    public void exportToCSV(String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            // Write header
            writer.append("Time (sec);Vipers;Birds;Rats\n");

            // Write each entry
            for (int i = 0; i < populationLog.size(); i++) {
                int[] entry = populationLog.get(i);
                writer.append(String.format("%d;%d;%d;%d\n", (int) (i * logInterval), entry[0], entry[1], entry[2]));
            }

            System.out.println("Log exported successfully to " + fileName);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }

}
