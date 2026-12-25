// Keeps track of where everyone is on the field using a 2D char array.
public class Pitch {
    public static final int ROWS = 9;
    public static final int COLS = 16;
    public static final int GOAL_TOP = 3;
    public static final int GOAL_BOTTOM = 5;
    public static final int KEEPER_COL = COLS - 2;

    public static final char EMPTY = '.';
    public static final char SPURS = 'S';
    public static final char DEFENDER = 'A';
    public static final char KEEPER = 'K';
    public static final char NET = 'G';
    public static final char POST = '#';

    // what movePlayer can return
    public static final int MOVED = 0;
    public static final int BLOCKED = 1;
    public static final int TACKLED = 2;

    // what shoot can return
    public static final int GOAL = 0;
    public static final int SAVED = 1;
    public static final int SHOT_BLOCKED = 2;
    public static final int WIDE = 3;
    public static final int TOO_FAR = 4;

    // {row, col} for each defender
    private static final int[][] DEFENDER_STARTS = {{2, 8}, {6, 8}, {4, 11}, {1, 12}, {7, 12}};

    private char[][] grid;
    private int playerRow;
    private int playerCol;
    private int keeperRow;

    public Pitch(int numDefenders) {
        setUp(numDefenders);
    }

    // resets everyone for a kickoff
    public void setUp(int numDefenders) {
        grid = new char[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS - 1; c++) {
                grid[r][c] = EMPTY;
            }
            if (r >= GOAL_TOP && r <= GOAL_BOTTOM) {
                grid[r][COLS - 1] = NET;
            } else {
                grid[r][COLS - 1] = POST;
            }
        }

        playerRow = 4;
        playerCol = 1;
        keeperRow = 4;
        grid[playerRow][playerCol] = SPURS;
        grid[keeperRow][KEEPER_COL] = KEEPER;

        for (int i = 0; i < numDefenders && i < DEFENDER_STARTS.length; i++) {
            int[] spot = DEFENDER_STARTS[i];
            grid[spot[0]][spot[1]] = DEFENDER;
        }
    }

    public void display() {
        printBorder();
        for (int r = 0; r < ROWS; r++) {
            System.out.print("|");
            for (int c = 0; c < COLS; c++) {
                System.out.print(" " + grid[r][c]);
            }
            System.out.println(" |");
        }
        printBorder();
    }

    private void printBorder() {
        System.out.print("+");
        for (int c = 0; c < COLS; c++) {
            System.out.print("--");
        }
        System.out.println("-+");
    }

    public int movePlayer(char direction) {
        int row = playerRow;
        int col = playerCol;
        if (direction == 'w') {
            row--;
        } else if (direction == 's') {
            row++;
        } else if (direction == 'a') {
            col--;
        } else if (direction == 'd') {
            col++;
        }

        // no check needed on the right, the goal line is always in the way
        if (row < 0 || row >= ROWS || col < 0) {
            return BLOCKED;
        }
        if (grid[row][col] == DEFENDER) {
            return TACKLED;
        }
        if (grid[row][col] != EMPTY) {
            return BLOCKED;
        }

        grid[playerRow][playerCol] = EMPTY;
        grid[row][col] = SPURS;
        playerRow = row;
        playerCol = col;
        return MOVED;
    }

    // Moves each defender one step closer to the player.
    // Returns true if one of them gets there.
    public boolean moveDefenders() {
        // use a second grid, otherwise a defender that moves down or right
        // gets found by the loop again and moves twice
        char[][] next = new char[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                next[r][c] = grid[r][c];
                if (grid[r][c] == DEFENDER) {
                    next[r][c] = EMPTY;
                }
            }
        }

        boolean tackled = false;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] != DEFENDER) {
                    continue;
                }

                int newRow = r;
                int newCol = c;
                if (Math.random() < 0.8) { // sometimes they just stand there
                    int rowGap = playerRow - r;
                    int colGap = playerCol - c;
                    if (Math.abs(rowGap) >= Math.abs(colGap)) {
                        newRow += Integer.signum(rowGap);
                    } else {
                        newCol += Integer.signum(colGap);
                    }
                }

                if (newRow == playerRow && newCol == playerCol) {
                    tackled = true;
                }
                // stay put if the square is taken
                if (grid[newRow][newCol] == DEFENDER || next[newRow][newCol] != EMPTY) {
                    newRow = r;
                    newCol = c;
                }
                next[newRow][newCol] = DEFENDER;
            }
        }

        grid = next;
        return tackled;
    }

    // keeper follows the player's row but doesn't leave the goal
    public void moveKeeper() {
        if (Math.random() >= 0.6) {
            return;
        }

        int newRow = keeperRow;
        if (playerRow > keeperRow && keeperRow < GOAL_BOTTOM) {
            newRow++;
        } else if (playerRow < keeperRow && keeperRow > GOAL_TOP) {
            newRow--;
        }

        if (grid[newRow][KEEPER_COL] == EMPTY) {
            grid[keeperRow][KEEPER_COL] = EMPTY;
            grid[newRow][KEEPER_COL] = KEEPER;
            keeperRow = newRow;
        }
    }

    // the ball goes straight right until it hits something
    public int shoot(int shotRange) {
        if (getDistanceToGoal() > shotRange) {
            return TOO_FAR;
        }

        int col = playerCol + 1;
        while (grid[playerRow][col] == EMPTY) {
            col++;
        }

        char hit = grid[playerRow][col];
        if (hit == DEFENDER) {
            return SHOT_BLOCKED;
        } else if (hit == KEEPER) {
            return SAVED;
        } else if (hit == NET) {
            return GOAL;
        }
        return WIDE;
    }

    public int getDistanceToGoal() {
        return COLS - 1 - playerCol;
    }
}
