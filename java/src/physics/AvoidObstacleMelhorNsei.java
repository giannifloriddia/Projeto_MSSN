package physics;

import processing.core.PVector;

import java.util.List;

public class AvoidObstacleMelhorNsei extends Behavior{

    private static final float AVOID_DIST = 0.8f;      // ~5 células à frente
    private static final float EMERGENCY_DIST = 0.25f; // ~1.5 células à volta

    public AvoidObstacleMelhorNsei(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        PVector rep = new PVector(0, 0);

        addRepulsion(me, me.eye.getFarSight(), AVOID_DIST, rep);
        addRepulsion(me, me.eye.getNearSight(), EMERGENCY_DIST, rep);

        if (rep.magSq() == 0)
            return new PVector(0, 0);

        rep.normalize();

        // Se for quase de frente contra uma parede, vira pela tangente (evita ping-pong 180°)
        if (me.getVel().magSq() > 1e-4f) {
            PVector velDir = me.getVel().copy().normalize();
            if (PVector.dot(rep, velDir) < -0.7f) {
                PVector perp = new PVector(velDir.y, -velDir.x);
                if (PVector.dot(perp, rep) < 0)
                    perp.mult(-1);
                rep = perp;
            }
        }

        return rep.mult(me.dna.maxSpeed);
    }

    private void addRepulsion(Boid me, List<Body> obstacles, float maxDist, PVector rep) {
        if (obstacles == null) return;
        float maxDistSq = maxDist * maxDist;
        for (Body body : obstacles) {
            PVector diff = PVector.sub(me.getPos(), body.getPos());
            float dSq = diff.magSq();
            if (dSq > 0 && dSq < maxDistSq) {
                diff.normalize().div(Math.max(dSq, 0.01f));
                rep.add(diff);
            }
        }
    }

}
