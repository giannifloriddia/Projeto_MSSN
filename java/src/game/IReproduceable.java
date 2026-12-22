package game;

import processing.core.PApplet;
import tools.SubPlot;

public interface IReproduceable {
    IReproduceable reproduce(PApplet p, SubPlot plt);
}
