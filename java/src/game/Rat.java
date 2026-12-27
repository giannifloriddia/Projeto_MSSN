package game;

import physics.*;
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
        setEnergy(GameConstants.INIT_OBJECT_ENERGY);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    protected Rat(PVector pos, float mass, float radius, int color, SubPlot plt, PApplet parent) {
        super(pos, mass, radius, color, plt, parent);
        this.parent = parent;
        this.plt = plt;
        setEnergy(GameConstants.INIT_OBJECT_ENERGY);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    protected Rat(GameObject o, DNA child, PApplet parent, SubPlot plt) {
        super(o, child, parent, plt);
        this.parent = parent;
        this.plt = plt;
        setEnergy(GameConstants.REPRO_ENERGY_COST);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    @Override
    public IReproduceable reproduceWith(GameObject partner, float dt, PApplet p, SubPlot plt) {
        float halfCost = GameConstants.REPRO_ENERGY_COST / 2f;
        this.changeEnergy(-halfCost);
        partner.changeEnergy(-halfCost);
        this.resetReproCoolDown();
        partner.resetReproCoolDown();
        DNA childDna = new DNA(this.getDna(), partner.getDna(), true);
        return new Rat(this, childDna, p, plt);
    }

    private void defineBehaviors() {
        addBehavior(new Wander(GameConstants.WEIGHT_WANDER));
        addBehavior(new Evade(getDna().weightEvade));
        addBehavior(new AvoidObstacle(getDna().weightAvoid));
        addBehavior(new Seek(getDna().weightSeek));
    }

    @Override
    public IReproduceable reproduce(float dt, PApplet p, SubPlot plt) {
        if (canReproduce()) {
            changeEnergy(-GameConstants.REPRO_ENERGY_COST);
            resetReproCoolDown();
            Rat newRat = new Rat(this, true, p, plt);
            newRat.setEnergy(GameConstants.REPRO_ENERGY_COST);
            return newRat;
        }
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
            changeEnergy(-GameConstants.RAT_ROCK_DRAIN * dt  * (1f - getDna().biomeTolerance));
        }
    }

}
