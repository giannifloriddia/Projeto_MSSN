package game;

import physics.*;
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
        setEnergy(GameConstants.INIT_OBJECT_ENERGY);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    protected Viper(PVector pos, float mass, float radius, int color, SubPlot plt, PApplet parent) {
        super(pos, mass, radius, color, plt, parent);
        this.parent = parent;
        this.plt = plt;
        setEnergy(GameConstants.INIT_OBJECT_ENERGY);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    protected Viper(GameObject o, DNA child, PApplet parent, SubPlot plt) {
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
        return new Viper(this, childDna, p, plt);
    }

    private void defineBehaviors() {
        addBehavior(new Wander(GameConstants.WEIGHT_WANDER));
        addBehavior(new Evade(getDna().weightEvade));
        addBehavior(new Pursuit(getDna().weightPursuit));
        addBehavior(new AvoidObstacle(getDna().weightAvoid));
    }

    @Override
    public IReproduceable reproduce(float dt, PApplet p, SubPlot plt) {
        if (canReproduce()) {
            changeEnergy(-GameConstants.REPRO_ENERGY_COST);
            resetReproCoolDown();
            Viper newViper = new Viper(this, true, p, plt);
            newViper.setEnergy(GameConstants.REPRO_ENERGY_COST);
            return newViper;
        }
        return null;
    }

    @Override
    public void eat(GameTerrain terrain) {

    }

    @Override
    public void energy_consuption(float dt, GameTerrain terrain) {
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal()
                || patch.getEstado() == GameConstants.PatchType.WATER.ordinal()){
            changeEnergy(-GameConstants.HAZARD_NONLETHAL_DRAIN * dt);
        } else if (patch.getEstado() == GameConstants.PatchType.GRASS.ordinal()){
            changeEnergy(-GameConstants.VIPER_GRASS_DRAIN * dt  * (1f - getDna().biomeTolerance));
        } else if (patch.getEstado() == GameConstants.PatchType.ROCKS.ordinal()){
            if (getEnergy() <= GameConstants.VIPER_BASKING_CAP) {
                changeEnergy(GameConstants.VIPER_ROCK_BASKING_GAIN * dt);
            }
        }
    }

}
