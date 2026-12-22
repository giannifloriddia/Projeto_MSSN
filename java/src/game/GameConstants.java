package game;
public class GameConstants {
    //Players
    public static String Player1;
    public static String Player2;

    //World
    public final static double[] WINDOW = {0, 10, 0, 10};

    //Terrain
    public final static int NROWS = 60, NCOLS = 75;
    public final static int radius = 2;

    public enum PatchType{
        WATER, OBSTACLES, FERTILE, GRASS, ROCKS, UNFERTILE
    }

    public final static double[] PATCH_TYPE_PROB = {0.19f, 0.15f, 0f, 0.23f, 0.195f, 0.235f};
    public final static int NSTATES = PatchType.values().length;
    public static int[][] TERRAIN_COLORS = {
            {37, 109, 123}, {0, 0, 0}, {169, 156, 149}, {86, 125, 70}, {128,128,128},{169, 156, 149}
    };
    public final static float[] REGENERATION_TIME = {20f, 60f}; //seconds

    //Game Population
    public final static float OBJECT_SIZE = .2f;
    public final static float OBJECT_MASS = 1f;
    public static int INIT_EACH_POPULATION;
    public final static float INIT_OBJECT_ENERGY = 500f;
    public final static float ENERGY_TOOK_BIOME = 4f;
    public final static int MAX_NUM_OBJECTS = 250;
    public static int[] VIPER_COLOR = {46, 46, 46};
    public static int[] HERON_COLOR = {244, 243, 239};
    public static int[] RAT_COLOR = {205, 92, 92};

    public final static long TIME_TO_HATCH = 5000;
    public final static long TIME_TO_LAY_EGG = 5000;
    public final static float HERON_DAMAGE_WATER = 5000;
    public final static float A = 5000;

    //Mutação e limites do Genoma
    // Mutation (configuráveis na GUI)
    public static boolean MUTATION_ON = true;
    public static float MUTATION_RATE = 0.3f;          // probabilidade por gene (0..1)
    public static float MUTATION_STD  = 0.15f;         // desvio padrão Gaussiano (sigma)
    // Limites (clamping) dos traits evolutivos
    public final static float MIN_SPEED = 0.5f,        MAX_SPEED = 4.0f;
    public final static float MIN_VISION_DIST = 0.6f,  MAX_VISION_DIST = 4.0f;
    public final static float MIN_VISION_ANGLE = (float) (Math.PI * 0.1);
    public final static float MAX_VISION_ANGLE = (float) (Math.PI * 0.5);
    public final static float MIN_TOLERANCE = 0.0f,    MAX_TOLERANCE = 1.0f;
    public final static float TOLERANCE_SPEED_PENALTY = 0.35f; // alpha: trade-off tolerância vs velocidade

    //Metabolismo/Tradeoffs/Terrenos
    //Dano Ambiente
    public static boolean DAMAGE_ON = false;
    //TradeOffs metabolismo
    public static float BASE_METABOLIC_COST  = 2.0f;   // gasto basal/seg
    public static float SPEED_ENERGY_WEIGHT  = 1.5f;   // w_v: custo * v_max^2
    public static float VISION_ENERGY_WEIGHT = 1.0f;   // w_s: custo * r_sense
    // Efeitos do terreno (por segundo)
    public final static float HERON_WATER_DRAIN       = 8.0f;
    public final static float VIPER_GRASS_DRAIN       = 6.0f;
    public final static float VIPER_ROCK_BASKING_GAIN = 10.0f;
    public final static float VIPER_BASKING_CAP       = 450.0f; // abaixo do limiar de reprodução!
    public final static float RAT_ROCK_DRAIN          = 6.0f;
    public final static float HAZARD_NONLETHAL_DRAIN  = 60.0f;  // usado se OBSTACLE_MORTALITY_ON == false

    //Alimentação, Predação e Reprodução
    // Ganhos de energia por alimentação / predação
    public final static float ENERGY_EAT_GRASS = 25f;  // substitui/ajusta ENERGY_TOOK_BIOME
    public final static float ENERGY_EAT_EGG   = 120f; // Rat saqueia ninho
    public final static float ENERGY_EAT_RAT   = 150f; // Viper caça Rat
    public final static float ENERGY_EAT_VIPER = 180f; // Heron caça Viper
    // Reprodução baseada em energia
    public final static float MAX_OBJECT_ENERGY      = 900f;
    public final static float REPRO_ENERGY_THRESHOLD = 650f;
    public final static float REPRO_ENERGY_COST      = 250f; // gasto do progenitor (ou energia inicial da cria)
    public final static float REPRO_COOLDOWN         = 5.0f; // segundos entre reproduções
    public final static int   MAX_NUM_EGGS           = 80;

    //Comportamentos
    // Steering weights
    public final static float WEIGHT_WANDER         = 1.0f;
    public final static float WEIGHT_PURSUIT        = 8.0f;
    public final static float WEIGHT_SEEK           = 6.0f;  // Rat -> Egg / Grass
    public final static float WEIGHT_EVADE          = 15.0f; // prioridade > perseguir
    public final static float WEIGHT_AVOID_OBSTACLE = 50.0f; // prioridade máxima


    /*
        public final static int INIT_ROCK_POPULATION = 25;
    public final static int INIT_PAPER_POPULATION = 25;
    public final static int INIT_SCIZOR_POPULATION = 25;
     */
}
