package game;

import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

public class Rat extends GameObject{

    private final PApplet parent;
    private final SubPlot plt;
    private final String path = "./java/images/rat.png";

    protected Rat(GameObject o, boolean mutate, PApplet parent, SubPlot plt) {
        super(o, mutate, parent, plt);
        this.parent = parent;
        this.plt = plt;
        energy = GameConstants.INIT_OBJECT_ENERGY;
        this.emoji = parent.loadImage(path);
    }

    protected Rat(PVector pos, float mass, float radius, int color, SubPlot plt, PApplet parent) {
        super(pos, mass, radius, color, plt, parent);
        this.parent = parent;
        this.plt = plt;
        energy = GameConstants.INIT_OBJECT_ENERGY;
        this.emoji = parent.loadImage(path);
    }

    @Override
    public GameObject reproduce(PApplet p, SubPlot plt) {
        return null;
    }

    @Override
    public void eat(GameTerrain terrain) {
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.GRASS.ordinal()){
            changeEnergy(GameConstants.ENERGY_EAT_GRASS);
            patch.setFertile();
        }
    }

    @Override
    public void energy_consuption(float dt, GameTerrain terrain) {
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal()
                || patch.getEstado() == GameConstants.PatchType.WATER.ordinal()){
            changeEnergy(-GameConstants.HAZARD_NONLETHAL_DRAIN * dt);
        } else if (patch.getEstado() == GameConstants.PatchType.ROCKS.ordinal()){
            changeEnergy(-GameConstants.RAT_ROCK_DRAIN * dt);
        }
    }

}
