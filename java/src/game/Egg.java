package game;

import processing.core.PApplet;
import processing.core.PImage;
import processing.core.PVector;
import tools.SubPlot;

import static game.GameConstants.TIME_TO_HATCH;

public class Egg {

    private final String path = "./java/images/eggs.png";
    private final PImage emoji;
    protected PVector pos;
    private final long startTimer;
    private final GameObject parentObject;

    public Egg(GameObject o, PApplet parent) {
        this.emoji = parent.loadImage(path);
        this.parentObject = o;
        this.pos = o.getPos();
        this.startTimer = System.currentTimeMillis();
    }

    public void display(PApplet p, SubPlot plt) {
        System.out.println("Chegou aqui!");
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

    public Heron hatch(PApplet p, SubPlot plt) {
        if (System.currentTimeMillis() - startTimer >= TIME_TO_HATCH) {
            if (parentObject instanceof Heron) {
                return new Heron(parentObject, false, p, plt);
            }
        }
        return null;
    }
}
