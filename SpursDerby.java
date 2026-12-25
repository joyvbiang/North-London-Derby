import java.util.Scanner;

// Spurs vs Arsenal
public class SpursDerby {
    public static final int GOALS_TO_WIN = 3;
    public static final int FULL_TIME = 90;
    public static final int MINUTES_PER_TURN = 2;
    public static final int START_DEFENDERS = 2;
    public static final int MAX_DEFENDERS = 5;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        printIntro();

        String again = "y";
        while (again.equals("y")) {
            Striker striker = chooseStriker(input);
            playMatch(input, striker);
            System.out.print("\nPlay again? (y/n): ");
            again = input.next().toLowerCase();
        }
        System.out.println("Thanks for playing, COYS!");
    }

    public static void printIntro() {
        System.out.println("NORTH LONDON DERBY 2026/27");
        System.out.println("Tottenham vs Arsenal");
        System.out.println();
        System.out.println("You are S. Get past the defenders (A) and the keeper (K)");
        System.out.println("and shoot into the net (G). First to " + GOALS_TO_WIN + " goals wins.");
        System.out.println("If you get tackled, Arsenal get a chance to score.");
        System.out.println();
        System.out.println("w/a/s/d to move, f to shoot");
        System.out.println("Shots go straight right, so line up with the net first.");
        System.out.println();
    }

    public static Striker chooseStriker(Scanner input) {
        Striker[] squad = {
            new Striker("Xavi Simons", 7, 2, 4),
            new Striker("Richarlison", 9, 1, 7),
            new Striker("James Maddison", 10, 1, 8),
            new Striker("Mathys Tel", 11, 2, 3)
        };

        System.out.println("Pick your player:");
        for (int i = 0; i < squad.length; i++) {
            System.out.println((i + 1) + ". " + squad[i]);
        }

        int choice = 0;
        while (choice < 1 || choice > squad.length) {
            System.out.print("Enter 1-" + squad.length + ": ");
            if (input.hasNextInt()) {
                choice = input.nextInt();
            } else {
                input.next(); 
            }
        }
        return squad[choice - 1];
    }

    public static void playMatch(Scanner input, Striker striker) {
        int spurs = 0;
        int arsenal = 0;
        int minute = 0;
        int defenders = START_DEFENDERS;
        boolean halfTimeShown = false;
        Pitch pitch = new Pitch(defenders);

        while (spurs < GOALS_TO_WIN && arsenal < GOALS_TO_WIN && minute < FULL_TIME) {
            if (minute >= 45 && !halfTimeShown) {
                System.out.println("\n--- Half time ---");
                halfTimeShown = true;
            }

            System.out.println("\n" + minute + "'  Spurs " + spurs + " - " + arsenal + " Arsenal");
            pitch.display();
            System.out.println("Distance to goal: " + pitch.getDistanceToGoal()
                    + " (" + striker.getName() + " can shoot from " + striker.getShotRange() + ")");
            System.out.print("Move (w/a/s/d/f): ");
            char action = input.next().toLowerCase().charAt(0);

            if (action == 'f') {
                int result = pitch.shoot(striker.getShotRange());
                if (result == Pitch.TOO_FAR) {
                    System.out.println("Too far out get closer");
                    continue; // doesn't use up a turn
                }

                if (result == Pitch.GOAL) {
                    System.out.println("GOAL! " + striker.getName() + " scores!");
                    spurs++;
                    if (defenders < MAX_DEFENDERS) {
                        defenders++;
                        System.out.println("Arsenal add another defender.");
                    }
                } else if (result == Pitch.SAVED) {
                    System.out.println("Saved by the keeper.");
                } else if (result == Pitch.SHOT_BLOCKED) {
                    System.out.println("Blocked by a defender. VAR says it's 'legal'");
                } else {
                    System.out.println("Wide! You weren't lined up with the net.");
                }
                minute += MINUTES_PER_TURN;
                pitch.setUp(defenders);
            } else if (action == 'w' || action == 'a' || action == 's' || action == 'd') {
                minute += MINUTES_PER_TURN;
                if (takeTurn(pitch, striker, action)) {
                    if (arsenalScore()) {
                        arsenal++;
                    }
                    pitch.setUp(defenders);
                }
            } else {
                System.out.println("Not a valid move.");
            }
        }

        printResult(spurs, arsenal);
    }

    // Moves the player, then Arsenal. Returns true if the player got tackled.
    public static boolean takeTurn(Pitch pitch, Striker striker, char direction) {
        int squaresMoved = 0;
        for (int i = 0; i < striker.getPace(); i++) {
            int result = pitch.movePlayer(direction);
            if (result == Pitch.TACKLED) {
                return true;
            } else if (result == Pitch.MOVED) {
                squaresMoved++;
            }
        }
        if (squaresMoved == 0) {
            System.out.println("You can't go that way.");
        }

        boolean tackled = pitch.moveDefenders();
        pitch.moveKeeper();
        return tackled;
    }

    // 50/50 chance that Arsenal score after a tackle
    public static boolean arsenalScore() {
        System.out.println("Tackled! Arsenal go on the counter...");
        if (Math.random() < 0.5) {
            System.out.println("and they score.");
            return true;
        }
        System.out.println("but Vicario saves it.");
        return false;
    }

    public static void printResult(int spurs, int arsenal) {
        System.out.println("\nFinal score: Spurs " + spurs + " - " + arsenal + " Arsenal");
        if (spurs > arsenal) {
            System.out.println("You win!");
        } else if (spurs < arsenal) {
            System.out.println("You lose. There's always next season.");
        } else {
            System.out.println("It's a draw.");
        }
    }
}
