package game;

import ca.AutomatoCelular;
import ca.MajorityCell;

public class GamePatch extends MajorityCell {
    private float fertileTimer = 0f;
    private final float timeToGrow;

    public GamePatch(AutomatoCelular ac, int linha, int coluna, float timeToGrow) {
        super(ac, linha, coluna);
        this.timeToGrow = timeToGrow;
    }

    public void setFertile(){
        estado = GameConstants.PatchType.FERTILE.ordinal();
        fertileTimer = 0f;
    }

    public void regenerate(float dt){
        if (estado == GameConstants.PatchType.FERTILE.ordinal()) {
            fertileTimer += dt;
            if (fertileTimer >= timeToGrow) {
                estado = GameConstants.PatchType.GRASS.ordinal();
                fertileTimer = 0f;
            }
        }
    }

}
