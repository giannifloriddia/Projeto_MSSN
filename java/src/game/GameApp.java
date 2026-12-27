package game;

import processing.core.PApplet;
import setup.IProcessingApp;
import tools.SubPlot;

public class GameApp implements IProcessingApp {

    private final float[] viewport = {0f, 0f, 1f, 1f};
    private SubPlot plt;
    private GameTerrain gt;
    private GamePopulation population;
    private int lastNonZeroSpeed = 1;
    private Runnable onSpeedChanged;

    public void setOnSpeedChanged(Runnable onSpeedChanged) {
        this.onSpeedChanged = onSpeedChanged;
    }

    @Override
    public void setup(PApplet p) {
        plt = new SubPlot(GameConstants.WINDOW, viewport, p.width, p.height);
        gt = new GameTerrain(p, plt);
        gt.setCoresEstado(getColors(p));
        gt.initRandomCustom(GameConstants.PATCH_TYPE_PROB);
        for (int i = 0; i < 10; i++)
            gt.majorityRule();
        population = new GamePopulation(p, plt, gt);
    }

    @Override
    public void draw(PApplet p, float dt) {
        float stepDt = Math.min(dt, 0.05f);
        int steps = Math.max(0, GameConstants.SIM_SPEED);
        for (int s = 0; s < steps; s++) {
            gt.regenerate(stepDt);
            population.update(stepDt, gt, p, plt);
            population.objectColisions(gt);
        }
        gt.display(p);
        population.display(p, plt);
        population.printInfo(p);
    }

    @Override
    public void mousePressed(PApplet p) {

    }

    @Override
    public void keyPressed(PApplet p) {
        if (p.key == 'v' || p.key == 'V') {
            population.toggleDebugVision();
        } else if (p.key == 'b' || p.key == 'B') {
            population.toggleDebugMating();
        } else if (p.key == ' ' || p.key == '0') {
            if (GameConstants.SIM_SPEED == 0) {
                setSpeed(lastNonZeroSpeed);
            } else {
                lastNonZeroSpeed = GameConstants.SIM_SPEED;
                setSpeed(0);
            }
        } else if (p.key == '1') {
            setSpeed(1);
        } else if (p.key == '2') {
            setSpeed(2);
        } else if (p.key == '4') {
            setSpeed(4);
        } else if (p.key == '8') {
            setSpeed(8);
        }
    }

    private void setSpeed(int speed) {
        if (speed > 0)
            lastNonZeroSpeed = speed;
        GameConstants.SIM_SPEED = speed;
        if (onSpeedChanged != null)
            onSpeedChanged.run();
    }

    private int[] getColors(PApplet p) {
        int[] colors = new int[GameConstants.NSTATES];
        for (int i = 0; i < GameConstants.NSTATES; i++){
            colors[i] = p.color(GameConstants.TERRAIN_COLORS[i][0], GameConstants.TERRAIN_COLORS[i][1], GameConstants.TERRAIN_COLORS[i][2]);
        }
        return colors;
    }
}
