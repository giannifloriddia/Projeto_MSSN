package game;

import physics.DNA;
import processing.core.PApplet;
import processing.core.PImage;
import processing.core.PVector;
import tools.SubPlot;

import static game.GameConstants.TIME_TO_HATCH;

public class Egg implements IReproduceable, ITarget {

    private final PImage emoji;
    private final PVector pos;
    private long startTimer;
    private final GameObject parentObject;
    private boolean hasHatched = false;
    private final DNA childDdna;

    public Egg(GameObject o, PApplet parent) {
        this(o, new DNA(o.getDna(), true), parent);
        this.startTimer = System.currentTimeMillis();
    }

    public Egg(GameObject o, DNA dna, PApplet parent) {
        String path = "./java/images/eggs.png";
        this.emoji = parent.loadImage(path);
        this.parentObject = o;
        this.pos = o.getPos().copy();
        this.startTimer = System.currentTimeMillis();
        this.childDdna = dna;
    }

    public GamePatch getPatch(GameTerrain terrain) {
        return (GamePatch) terrain.world2Cell(pos.x, pos.y);
    }

    public void display(PApplet p, SubPlot plt) {
        p.pushMatrix();
        float[] pp = plt.getPixelCoord(pos.x, pos.y);
        p.translate(pp[0], pp[1]);

        if (emoji != null) {
            float scaleFactor = .25f;
            p.scale(scaleFactor);
            p.imageMode(PApplet.CENTER);
            p.image(emoji, 0, 0);
        } else {
            throw new RuntimeException("WARNING: Images not loaded correctly, fix path.");
        }
        p.popMatrix();
    }

    public GameObject reproduce(float dt, PApplet p, SubPlot plt) {
        if (System.currentTimeMillis() - startTimer >= TIME_TO_HATCH) {
            if (parentObject instanceof Heron) {
                hasHatched = true;
                Heron h = new Heron(parentObject, childDdna, p, plt);
                h.setPos(this.pos.copy());
                h.setEnergy(GameConstants.REPRO_ENERGY_COST);
                return h;
            }
        }
        return null;
    }

    public boolean getHasHatched() {
        return hasHatched;
    }

    @Override
    public PVector getPos() {
        return pos;
    }
}
