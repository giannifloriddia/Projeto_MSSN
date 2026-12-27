package game;

import physics.*;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

public class Heron extends GameObject implements IOviparos {

    private final PApplet parent;
    private final SubPlot plt;
    private final String path = "./java/images/heron.png";

    protected Heron(GameObject o, boolean mutate, PApplet parent, SubPlot plt) {
        super(o, mutate, parent, plt);
        this.parent = parent;
        this.plt = plt;
        setEnergy(GameConstants.INIT_OBJECT_ENERGY);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    protected Heron(PVector pos, float mass, float radius, int color, SubPlot plt, PApplet parent) {
        super(pos, mass, radius, color, plt, parent);
        this.parent = parent;
        this.plt = plt;
        setEnergy(GameConstants.INIT_OBJECT_ENERGY);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    protected Heron(GameObject o, DNA child, PApplet parent, SubPlot plt) {
        super(o, child, parent, plt);
        this.parent = parent;
        this.plt = plt;
        setEnergy(GameConstants.REPRO_ENERGY_COST);
        this.emoji = parent.loadImage(path);
        defineBehaviors();
    }

    @Override
    public IReproduceable reproduceWith(GameObject partner, float dt, PApplet p, SubPlot plt) {
        if (p.random(1) >= GameConstants.PROB_LAY_EGG * dt)
            return null;
        else {
            float halfCost = GameConstants.REPRO_ENERGY_COST / 2f;
            this.changeEnergy(-halfCost);
            partner.changeEnergy(-halfCost);
            this.resetReproCoolDown();
            partner.resetReproCoolDown();
            DNA childDna = new DNA(this.getDna(), partner.getDna(), true);
            return new Egg(this, childDna, p);
        }
    }

    private void defineBehaviors() {
        addBehavior(new Wander(GameConstants.WEIGHT_WANDER));
        addBehavior(new AvoidObstacle(getDna().weightAvoid));
        addBehavior(new Pursuit(getDna().weightPursuit));
    }

    @Override
    public IReproduceable reproduce(float dt, PApplet p, SubPlot plt) {
        if (canReproduce() && p.random(1) < GameConstants.PROB_LAY_EGG * dt) {
            changeEnergy(-GameConstants.REPRO_ENERGY_COST);
            resetReproCoolDown();
            return placeEgg();
        }
        return null;
    }

    @Override
    public void eat(GameTerrain terrain) {
        /*
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.GRASS.ordinal()) {
            energy += GameConstants.ENERGY_TOOK_BIOME;
            patch.setFertile();
        }
       */
    }

    @Override
    public void energy_consuption(float dt, GameTerrain terrain) {
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal()) {
            changeEnergy(-GameConstants.HAZARD_NONLETHAL_DRAIN * dt);
        } else if (patch.getEstado() == GameConstants.PatchType.WATER.ordinal()) {
            changeEnergy(-GameConstants.HERON_WATER_DRAIN * dt * (1f - getDna().biomeTolerance));
        }
    }

    @Override
    public Egg placeEgg() {
        return new Egg(this, dna, parent);
    }

}
