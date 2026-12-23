package physics;

import game.ITarget;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

import java.util.ArrayList;
import java.util.List;

public class Eye {
    private final List<Body> allTrackingBodies;
    private List<Body> farSight;
    private List<Body> nearSight;
    private Boid me = null;
    protected Body target;
    protected ITarget preyTarget;
    protected Body predatorTarget;

    public Eye(Boid me, List<Body> allTrackingBodies) {
        this.me = me;
        this.allTrackingBodies = allTrackingBodies;
        if (!allTrackingBodies.isEmpty())
            target = allTrackingBodies.getFirst();
    }

    public Eye(Boid me, Eye eye){
        allTrackingBodies = eye.allTrackingBodies;
        this.me = me;
        target = eye.target;
    }

    public List<Body> getFarSight() {
        return farSight;
    }

    public List<Body> getNearSight() {
        return nearSight;
    }

    public void look(){
        farSight = new ArrayList<>();
        nearSight = new ArrayList<>();
        for (Body b : allTrackingBodies) {
            if (farSight(b.getPos())) {
                farSight.add(b);
            }
            if (nearSight(b.getPos())) {
                nearSight.add(b);
            }
        }
    }

    private boolean inSight(PVector t, float maxDistance, float maxAngle) {
        PVector r = PVector.sub(t, me.getPos());
        float d = r.mag();
        float angle = PVector.angleBetween(r, me.getVel());
        return ((d>0) && (d < maxDistance) && (angle < maxAngle));
    }

    private boolean farSight(PVector t) {
        return inSight(t, me.dna.visionDistance,me.dna.visionAngle);
    }

    private boolean nearSight(PVector t) {
        return inSight(t, me.dna.visionSafeDistance, (float) Math.PI);
    }

    public void display(PApplet p, SubPlot plt) {
        p.pushStyle();
        p.pushMatrix();
        float[] pp = plt.getPixelCoord(me.getPos().x, me.getPos().y);
        p.translate(pp[0], pp[1]);
        p.rotate(-me.getVel().heading());
        p.noFill();
        p.stroke(255,0,0);
        p.strokeWeight(3);
        float[] dd1 = plt.getDimInPixel(me.dna.visionDistance, me.dna.visionDistance);
        float[] dd2 = plt.getDimInPixel(me.dna.visionSafeDistance, me.dna.visionSafeDistance);
        p.rotate(me.dna.visionAngle);
        p.line(0,0,dd1[0],0);
        p.rotate(-2*me.dna.visionAngle);
        p.line(0,0,dd1[0],0);
        p.rotate(me.dna.visionAngle);
        p.arc(0,0,2*dd1[0],2*dd1[0],-me.dna.visionAngle,me.dna.visionAngle);
        p.stroke(255,0,255);
        p.circle(0,0,2*dd2[1]);
        p.popMatrix();
        p.popStyle();
    }

    public <T extends ITarget> T findClosestInSight(List<T> candidates, boolean fullCircle) {
        T closest = null;
        float minDistSq = Float.MAX_VALUE;
        for (T b : candidates) {
            if (b == me) continue;
            boolean visible = fullCircle
                    ? inSight(b.getPos(), me.dna.visionDistance, (float) Math.PI)
                    : farSight(b.getPos());
            if (visible) {
                float dsq = PVector.sub(b.getPos(), me.getPos()).magSq();
                if (dsq < minDistSq) {
                    minDistSq = dsq;
                    closest = b;
                }
            }
        }
        return closest;
    }

    public void setPreyTarget(ITarget preyTarget) {
        this.preyTarget = preyTarget;
    }

    public void setPredatorTarget(Body predatorTarget) {
        this.predatorTarget = predatorTarget;
    }

    public void displayTargets(PApplet p, SubPlot plt) {
        float[] mePos = plt.getPixelCoord(me.getPos().x, me.getPos().y);
        p.pushStyle();
        p.strokeWeight(2);

        if (preyTarget != null) {
            float[] tPos = plt.getPixelCoord(preyTarget.getPos().x, preyTarget.getPos().y);
            p.stroke(0, 255, 0); // verde = a perseguir presa ou ovo
            p.line(mePos[0], mePos[1], tPos[0], tPos[1]);
        }
        if (predatorTarget != null) {
            float[] tPos = plt.getPixelCoord(predatorTarget.getPos().x, predatorTarget.getPos().y);
            p.stroke(255, 0, 0); // vermelho = a fugir de predador
            p.line(mePos[0], mePos[1], tPos[0], tPos[1]);
        }
        p.popStyle();
    }
}
