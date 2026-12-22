package game;

import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

public class Viper extends GameObject{

    private final PApplet parent;
    private final SubPlot plt;
    private final String path = "./java/images/viper.png";

    protected Viper(GameObject o, boolean mutate, PApplet parent, SubPlot plt) {
        super(o, mutate, parent, plt);
        this.parent = parent;
        this.plt = plt;
        energy = GameConstants.INIT_OBJECT_ENERGY;
        this.emoji = parent.loadImage(path);
    }

    protected Viper(PVector pos, float mass, float radius, int color, SubPlot plt, PApplet parent) {
        super(pos, mass, radius, color, plt, parent);
        this.parent = parent;
        this.plt = plt;
        energy = GameConstants.INIT_OBJECT_ENERGY;
        this.emoji = parent.loadImage(path);
    }

    @Override
    public void eat(GameTerrain terrain) {
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.ROCKS.ordinal()){
            if (this.energy <= GameConstants.VIPER_BASKING_CAP) {
                energy += GameConstants.VIPER_ROCK_BASKING_GAIN;
            }
        }
    }

    @Override
    public void energy_consuption(float dt, GameTerrain terrain) {
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal()
                || patch.getEstado() == GameConstants.PatchType.WATER.ordinal()){
            energy -= GameConstants.HAZARD_NONLETHAL_DRAIN * dt;
        } else if (patch.getEstado() == GameConstants.PatchType.GRASS.ordinal()){
            energy -= GameConstants.VIPER_GRASS_DRAIN * dt;
        }
    }

}
