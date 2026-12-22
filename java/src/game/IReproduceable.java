package game;

import processing.core.PApplet;
import tools.SubPlot;

public interface IReproduceable {
    GameObject reproduce(PApplet p, SubPlot plt);
}
