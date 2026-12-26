package setup;

import game.SimulatorGUI;

import javax.swing.SwingUtilities;

public class ProcessingSetup {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulatorGUI("Artificial Life Simulator").show());
    }
}
