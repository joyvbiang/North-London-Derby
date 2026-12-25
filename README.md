North London Derby

A turn-based soccer game you play in the terminal. Pick a Spurs player, get past the Arsenal defenders, and score. First to 3 goals wins, or whoever is ahead after 90 minutes.

How to run it

You need a Java JDK installed.

javac *.java
java SpursDerby

How to play:
w a s d to move, f to shoot.
Shots go straight right, so line up with the net (G) first.
Each player has a different pace and shooting range.
If a defender (A) tackles you, Arsenal get a 50% chance to score.
Arsenal add a defender each time you score, up to 5.

How it works:
Pitch.java keeps the field in a 2D char array and handles movement, tackles, and shots.
Striker.java stores each player's stats.
SpursDerby.java runs the menus and the match
