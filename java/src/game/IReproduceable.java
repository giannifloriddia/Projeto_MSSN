package game;

import processing.core.PApplet;
import tools.SubPlot;

public interface IReproduceable {
    IReproduceable reproduce(float dt, PApplet p, SubPlot plt);
}
