public class Striker {
    private String name;
    private int number;
    private int pace; // squares moved per turn
    private int shotRange; // max columns from the goal line

    public Striker(String name, int number, int pace, int shotRange) {
        this.name = name;
        this.number = number;
        this.pace = pace;
        this.shotRange = shotRange;
    }

    public String getName() {
        return name;
    }

    public int getNumber() {
        return number;
    }

    public int getPace() {
        return pace;
    }

    public int getShotRange() {
        return shotRange;
    }

    public String toString() {
        return name + " #" + number + " (pace " + pace + ", range " + shotRange + ")";
    }
}
