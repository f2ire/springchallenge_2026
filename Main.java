import java.util.*;
import java.util.stream.Collectors;
import java.io.*;
import java.math.*;

class Player {

    public static void main(String args[]) {
        Scanner in = new Scanner(System.in);
        int width = in.nextInt();
        int height = in.nextInt();
        if (in.hasNextLine()) {
            in.nextLine();
        }

        CellType[][] grid = new CellType[height][width];

        for (int i = 0; i < height; i++) {
            String line = in.nextLine();
            System.err.println(line);
            grid[i] = line.chars().mapToObj(c -> CellType.from((char) c)).toArray(CellType[]::new);
        }

        // game loop
        Point my_shack = findCell(grid, CellType.MY_SHACK);
        Point enemy_shack = findCell(grid, CellType.ENEMY_SHACK);
        Map<Integer, Troll> trolls = new HashMap<>();

        List<Point> dropPoints = defineFreeBorder(my_shack, grid);

        // SETUP
        while (true) {
            String instructions = "";
            for (int i = 0; i < 2; i++) {
                int plum = in.nextInt();
                int lemon = in.nextInt();
                int apple = in.nextInt();
                int banana = in.nextInt();
                int iron = in.nextInt();
                int wood = in.nextInt();
            }

            List<Tree> trees = new ArrayList<>();
            int treesCount = in.nextInt();
            for (int i = 0; i < treesCount; i++) {
                String type = in.next();
                int x = in.nextInt();
                int y = in.nextInt();
                int size = in.nextInt();
                int health = in.nextInt();
                int fruits = in.nextInt();
                int cooldown = in.nextInt();

                trees.add(new Tree(type, x, y, size, health, fruits, cooldown));
            }

            int trollsCount = in.nextInt();
            for (int i = 0; i < trollsCount; i++) {
                int id = in.nextInt();
                int player = in.nextInt();
                int x = in.nextInt();
                int y = in.nextInt();
                int movementSpeed = in.nextInt();
                int carryCapacity = in.nextInt();
                int harvestPower = in.nextInt();
                int chopPower = in.nextInt();
                int carryPlum = in.nextInt();
                int carryLemon = in.nextInt();
                int carryApple = in.nextInt();
                int carryBanana = in.nextInt();
                int carryIron = in.nextInt();
                int carryWood = in.nextInt();

                if (trolls.containsKey(id)) {
                    trolls.get(id).updateTroll(x, y, carryPlum, carryLemon, carryApple, carryBanana, carryIron,
                            carryWood);
                } else {

                    Troll troll = new Troll(id, player, x, y, movementSpeed, carryCapacity, harvestPower, chopPower,
                            carryPlum, carryLemon, carryApple, carryBanana, carryIron, carryWood);
                    trolls.put(id, troll);
                }

            }

            for (var entry : trolls.entrySet()) {
                Troll troll = entry.getValue();
                if (troll.getPlayer() == 0) {
                    troll.updateTarget(trees, dropPoints);
                    instructions += troll.computeAction();
                }
            }

            System.out.println(instructions);
        }
    }

    public static Point findCell(CellType[][] grid, CellType target) {
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == target) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    public static List<Point> defineFreeBorder(Point pos, CellType[][] grid) {
        int[] dx = { -1, 0, 1, 0 };
        int[] dy = { 0, 1, 0, -1 };
        List<Point> borderList = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            int nx = pos.x() + dx[i];
            int ny = pos.y() + dy[i];
            if (nx < 0 || nx >= grid[0].length || ny < 0 || ny >= grid.length) {
                continue;
            }
            if (grid[ny][nx] == CellType.GRASS) {
                borderList.add(new Point(nx, ny));
            }
        }
        return borderList;
    }
}

enum CellType {
    GRASS, MY_SHACK, ENEMY_SHACK;

    static CellType from(char c) {
        return switch (c) {
            case '.' -> GRASS;
            case '1' -> ENEMY_SHACK;
            case '0' -> MY_SHACK;
            default -> throw new IllegalArgumentException("Unknown celltype : " + c);
        };
    }
}

enum TrollState {
    GOING_TO_TREE, AT_TREE, GOING_TO_SHACK, AT_SHACK;
}

record Point(int x, int y) {
}

class Tree {

    private final String type;
    private final Point position;
    private int size;
    private int health;
    private int fruits;
    private int cooldown;

    public Tree(String type, int x, int y, int size, int health, int fruits, int cooldown) {
        this.type = type;
        this.position = new Point(x, y);
        this.size = size;
        this.health = health;
        this.fruits = fruits;
        this.cooldown = cooldown;
    }

    public Point getPos() {
        return this.position;
    }

    public int getFruits() {
        return this.fruits;
    }
}

class Troll {

    // Game attribute
    private final int id;
    private final int player;
    private int x;
    private int y;
    private int movementSpeed;
    private int carryCapacity;
    private int harvestPower;
    private int chopPower;
    private int carryPlum;
    private int carryLemon;
    private int carryApple;
    private int carryBanana;
    private int carryIron;
    private int carryWood;

    // Other
    private TrollState state;
    private Point target;

    public Troll(int id, int player, int x, int y, int movementSpeed, int carryCapacity, int harvestPower,
            int chopPower, int carryPlum, int carryLemon, int carryApple, int carryBanana, int carryIron,
            int carryWood) {
        this.id = id;
        this.player = player;
        this.movementSpeed = movementSpeed;
        this.carryCapacity = carryCapacity;
        this.harvestPower = harvestPower;
        this.chopPower = chopPower;
        this.state = TrollState.GOING_TO_TREE;
        this.updateTroll(x, y, carryPlum, carryLemon, carryApple, carryBanana, carryIron, carryWood);
    }

    public void updateTroll(int x, int y, int carryPlum, int carryLemon, int carryApple, int carryBanana, int carryIron,
            int carryWood) {
        this.x = x;
        this.y = y;
        this.carryPlum = carryPlum;
        this.carryApple = carryApple;
        this.carryLemon = carryLemon;
        this.carryBanana = carryBanana;
        this.carryIron = carryIron;
        this.carryWood = carryWood;
        updateState(this.target);
    }

    public int getId() {
        return this.id;
    }

    public int getPlayer() {
        return this.player;
    }

    public int getCurrentCapacity() {
        return this.carryApple + this.carryBanana + this.carryLemon + this.carryPlum + this.carryWood + this.carryIron;
    }

    public boolean isFull() {
        return getCurrentCapacity() >= carryCapacity;
    }

    public int manhattanDistance(Point pos) {
        return Math.abs(this.x - pos.x()) + Math.abs(this.y - pos.y());
    }

    public void updateTarget(List<Tree> trees, List<Point> dropPoints) {
        switch (this.state) {
            case TrollState.GOING_TO_TREE:
                Tree closest = trees.stream()
                        .filter(tree -> tree.getFruits() > 0)
                        .min(Comparator.comparingInt(tree -> this.manhattanDistance(tree.getPos())))
                        .orElse(null);
                if (closest != null) {
                    this.target = closest.getPos();
                } else {
                    this.target = null;
                }
                break;
            case TrollState.GOING_TO_SHACK:
                Point dropPos = dropPoints.stream()
                        .min(Comparator.comparingInt(pos -> this.manhattanDistance(pos)))
                        .orElse(null);
                this.target = dropPos;
                break;
            default:
                break;
        }
    }

    public void updateState(Point target) {
        if (target == null) {
            return;
        }
        if (target.x() == this.x && target.y() == this.y) {
            this.state = switch (this.state) {
                case GOING_TO_TREE -> TrollState.AT_TREE;
                case GOING_TO_SHACK -> TrollState.AT_SHACK;
                default -> this.state;
            };
        }
        if (this.isFull()) {
            this.state = switch (this.state) {
                case AT_TREE -> TrollState.GOING_TO_SHACK;
                default -> this.state;
            };
        } else {
            this.state = switch (this.state) {
                case AT_SHACK -> TrollState.GOING_TO_TREE;
                default -> this.state;
            };
        }
    }

    public String computeAction() {
        if (this.target == null) {
            return "WAIT;";
        }
        switch (this.state) {
            case GOING_TO_SHACK, GOING_TO_TREE:
                return "MOVE %d %d %d;".formatted(this.id, this.target.x(), this.target.y());
            case AT_SHACK:
                return "DROP %d;".formatted(this.id);
            case AT_TREE:
                return "HARVEST %d;".formatted(this.id);
            default:
                return "WAIT;";
        }
    }
}