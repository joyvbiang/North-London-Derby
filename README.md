Lasagnegate

A strategy game you play in the terminal, based on the last day of the 2005-06 season. The Spurs squad ate bad lasagne, and you are the team doctor with 6 hours to get them ready for West Ham.

How to run it

You need a Java JDK installed. Open a terminal in the folder with the Java files and type:

javac *.java
java Main



How to play

Each hour you pick one action:

Rehydrate a player (uses water)
Give medicine to a sick player (uses medicine, small risk)
Give a pep talk (free, but it can backfire)
Seal the kitchen to stop new cases for 2 hours (once per game)

Sick players lose fitness every hour, and the illness can spread. The squad's average fitness decides how likely Spurs are to score in the match.

How it works
Main.java runs the menus, the treatments, and the match
Clinic.java tracks the time and supplies
Squad.java holds the six players
Player.java stores each player's fitness and whether they are sick
