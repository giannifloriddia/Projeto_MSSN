package game;

import processing.core.PApplet;
import tools.SubPlot;

public interface IObjects {
    GameObject reproduce(PApplet p, SubPlot plt);
    void eat(GameTerrain terrain);
    void energy_consuption(float dt, GameTerrain terrain);
    boolean die();
}
