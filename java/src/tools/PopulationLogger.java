package tools;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

public class PopulationLogger {
    private final ArrayList<int[]> populationLog;
    private final ArrayList<float[]> dnaLog;
    private final float logInterval = 1.0f; // segundos simulados
    private float elapsed = 0f;

    private static final String[] SPECIES = {"Viper", "Bird", "Rat"};
    private static final String[] DNA_TRAITS = {
            "MaxSpeed", "VisionDistance", "VisionAngle", "BiomeTolerance",
            "WeightPursuit", "WeightSeek", "WeightEvade", "WeightAvoid"
    };

    public PopulationLogger() {
        this.populationLog = new ArrayList<>();
        this.dnaLog = new ArrayList<>();
    }

    public void logPopulation(float dt, int vipers, int herons, int rats, float[] dnaStats) {
        elapsed += dt;
        if (elapsed >= logInterval) {
            populationLog.add(new int[]{vipers, herons, rats});
            dnaLog.add(dnaStats != null ? dnaStats : new float[SPECIES.length * DNA_TRAITS.length]);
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

    private static String dnaHeader() {
        StringBuilder header = new StringBuilder();
        for (String species : SPECIES) {
            for (String trait : DNA_TRAITS) {
                header.append(";").append(species).append("_avg").append(trait);
            }
        }
        return header.toString();
    }

    private static String dnaRow(int[] entry, float[] stats) {
        StringBuilder row = new StringBuilder();
        for (int s = 0; s < SPECIES.length; s++) {
            for (int t = 0; t < DNA_TRAITS.length; t++) {
                float value = stats[s * DNA_TRAITS.length + t];
                if (entry[s] == 0) {
                    row.append(";");
                } else {
                    row.append(String.format(Locale.US, ";%.4f", value));
                }
            }
        }
        return row.toString();
    }

    public void exportToCSV(String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            // Write header
            writer.append("Time (sec);Vipers;Birds;Rats").append(dnaHeader()).append("\n");

            // Write each entry
            for (int i = 0; i < populationLog.size(); i++) {
                int[] entry = populationLog.get(i);
                float[] stats = dnaLog.get(i);
                writer.append(String.format("%d;%d;%d;%d", (int) (i * logInterval), entry[0], entry[1], entry[2]));
                writer.append(dnaRow(entry, stats));
                writer.append("\n");
            }

            System.out.println("Log exported successfully to " + fileName);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }

}
