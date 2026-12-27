package game;

import physics.*;
import processing.core.PApplet;
import processing.core.PImage;
import processing.core.PVector;
import tools.SubPlot;

public abstract class GameObject extends Boid implements IObjects, IReproduceable {
    private float energy;
    protected PImage emoji;
    private float reproCoolDown = 0f;

    protected GameObject(GameObject o, boolean mutate, PApplet p, SubPlot plt) {
        super(o.pos, o.mass, o.radius, o.color, plt, p);
        if (o.eye != null)
            eye = new Eye(this, o.eye);
        dna = new DNA(o.dna, mutate);
        this.reproCoolDown = GameConstants.REPRO_COOLDOWN;
    }

    protected GameObject(PVector pos, float mass, float radius, int color, SubPlot plt, PApplet p) {
        super(pos, mass, radius, color, plt, p);
    }

    protected GameObject(GameObject o, DNA childDNA, PApplet p, SubPlot plt) {
        super(o.pos, o.mass, o.radius, o.color, plt, p);
        if (o.eye != null)
            eye = new Eye(this, o.eye);
        this.dna = childDNA;
        this.reproCoolDown = GameConstants.REPRO_COOLDOWN;
    }

    abstract public IReproduceable reproduceWith(GameObject partner, float dt, PApplet p, SubPlot plt);

    /*
    @Override
    public void energy_consuption(float dt, GameTerrain terrain) {
        GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal()){
            energy -= 100f;
        }
    }
     */

    public void updateCoolDown(float dt) {
        if (reproCoolDown > 0f){
            reproCoolDown -= dt;
        }
    }

    public boolean canReproduce() {
        return energy >= GameConstants.REPRO_ENERGY_THRESHOLD && reproCoolDown <= 0f;
    }

    public void resetReproCoolDown(){
        reproCoolDown = GameConstants.REPRO_COOLDOWN;
    }

    public GamePatch getPatch(GameTerrain terrain) {
        return (GamePatch) terrain.world2Cell(pos.x, pos.y);
    }

    @Override
    public IReproduceable reproduce(float dt, PApplet p, SubPlot plt) {
        switch (this) {
            case Rat rat -> {
                return new Rat(rat, true, p, plt);
            }
            case Heron heron -> {
                return new Heron(heron, true, p, plt);
            }
            case Viper viper -> {
                return new Viper(viper, true, p, plt);
            }
            default -> {
                System.out.println("WARNING: Object " + this.getClass() + " can't be reproduced!");
                return null;
            }
        }
    }

    @Override
    public boolean die() {
        return (energy < 0);
    }

    @Override
    public void display(PApplet p, SubPlot plt) {
        p.pushMatrix();
        float[] pp = plt.getPixelCoord(pos.x, pos.y);
        p.translate(pp[0], pp[1]);
        p.rotate(-vel.heading());

        if (emoji != null) {
            float scaleFactor = .1f;
            p.scale(scaleFactor);
            p.imageMode(PApplet.CENTER);
            p.image(emoji, 0, 0);
        } else {
            throw new RuntimeException("WARNING: Images not loaded correctly, fix path.");
            /*
            float scaleFactor = .5f;
            p.scale(scaleFactor);
            super.display(p, plt);
             */
        }
        p.popMatrix();
    }

    public void changeEnergy(float e) {
        energy += e;
        if (energy >= GameConstants.MAX_OBJECT_ENERGY)
            energy = GameConstants.MAX_OBJECT_ENERGY;
    }

    public void setEnergy(float e) {
        energy = e;
    }

    public float getEnergy() {
        return energy;
    }

    public float getReproCoolDown() {
        return reproCoolDown;
    }

    public void setReproCoolDown(float reproCoolDown) {
        this.reproCoolDown = reproCoolDown;
    }
}
