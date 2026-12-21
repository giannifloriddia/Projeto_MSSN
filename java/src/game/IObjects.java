package game;

public interface IObjects {
    //public GameObject reproduce(boolean mutate);
    void eat(GameTerrain terrain);
    void energy_consuption(float dt, GameTerrain terrain);
    boolean die();
}
