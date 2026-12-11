
import swiftbot.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;

public class GroupProject
{

	static boolean useRobot = true;

	static String[] colours = {"red", "green", "blue", "yellow"};

	static ArrayList<String> pattern = new ArrayList<>();

	static Random dice = new Random();

	static SwiftBotAPI swiftBot;

	// LEDs and RGB values match the order of colours
	static Underlight[] leds;

	static int[][] rgb = {{255, 0, 0}, {0, 255, 0}, {0, 0, 255}, {255, 255, 0}};

	// Change these after testing the SwiftBot

	static double cmPerSpeedSecond = 0.3;

	static int turnSpeed = 50;

	static int turnTime = 500;

	static String buttonPressed = "";

	public static void addRandomColour(){

		int roll = dice.nextInt(colours.length);

		String picked = colours[roll];

		pattern.add(picked);

	}
	

	public static void showPattern() {

		for (int i = 0; i < pattern.size(); i++)

		{

			System.out.println(pattern.get(i));

		}

	}
	
public static String readColour(Scanner input)
{
String typed = "";
boolean valid = false;
while (!valid)
{
typed = input.nextLine().trim().toLowerCase();
for (int i = 0; i < colours.length; i++)
{
if (typed.equals(colours[i]))
{
valid = true;
}
}
if (!valid)
{
System.out.println("Please type one of: red, green, blue, yellow");
}
}
return typed;
}
public static boolean checkPlayer(Scanner input)
{
for (int i = 0; i < pattern.size(); i++)
{
String pressed = readColour(input);
if (!pressed.equals(pattern.get(i)))
{
return false;
}
}
return true;
}
public static void showStatus(int round, int score)
{
System.out.println("Round " + round + " | Score: " + score);
}
public static boolean askContinue(Scanner input)
{
System.out.println("Do you want to continue or quit? (type c or q)");
String answer = "";
while (!answer.equals("c") && !answer.equals("q"))
{
answer = input.nextLine().trim().toLowerCase();
if (!answer.equals("c") && !answer.equals("q"))
{
System.out.println("Please type c to continue or q to quit.");
}
}
return answer.equals("c");
}
public static int diveSpeed(int score)
{
if (score < 5)
{
return 40;
}
else if (score >= 10)
{
return 100;
}
else
{
return score * 10;
}
}
public static void celebrationDive(int score)
{
System.out.println("Celebration dive at speed " + diveSpeed(score) + 
"!");
}
public static void setupSwiftBot()
{
try
{
swiftBot = SwiftBotAPI.INSTANCE;
leds = new Underlight[] {Underlight.FRONT_LEFT, Underlight.FRONT_RIGHT,
Underlight.BACK_LEFT, Underlight.BACK_RIGHT};
}
catch (Exception e)
{
System.out.println("Could not connect to the SwiftBot.");
System.exit(5);
}
}
public static void pause(int ms)
{
try
{
Thread.sleep(ms);
}
catch (InterruptedException e)
{
System.out.println("Pause interrupted");
}
}
public static void lightColour(String colour, int ms)
{
for (int i = 0; i < colours.length; i++)
{
if (colour.equals(colours[i]))
{
try
{
swiftBot.setUnderlight(leds[i], rgb[i]);
pause(ms);
swiftBot.disableUnderlights();
}
catch (Exception e)
{
System.out.println("LED error");
}
}
}
}
public static void readyFlash()
{
for (int flash = 0; flash < 3; flash++)
{
try
{
for (int i = 0; i < leds.length; i++)
{
swiftBot.setUnderlight(leds[i], rgb[i]);
}
pause(300);
swiftBot.disableUnderlights();
pause(300);
}
catch (Exception e)
{
System.out.println("LED error");
}
}
}
// Blinks the pattern on the LEDs
public static void showSequenceLEDs()
{
for (int i = 0; i < pattern.size(); i++)
{
lightColour(pattern.get(i), 500);
pause(500);
}
}
// Waits for a button press and returns the colour
public static String readButtonPress()
{
buttonPressed = "";
try
{
swiftBot.enableButton(Button.A, () -> { buttonPressed = "red"; });
swiftBot.enableButton(Button.B, () -> { buttonPressed = "green"; });
swiftBot.enableButton(Button.X, () -> { buttonPressed = "blue"; });
swiftBot.enableButton(Button.Y, () -> { buttonPressed = "yellow"; });
while (buttonPressed.equals(""))
{
pause(50);
}
swiftBot.disableAllButtons();
}
catch (Exception e)
{
System.out.println("Button error");
}
lightColour(buttonPressed, 300);
return buttonPressed;
}
// Button version of checkPlayer()
public static boolean checkPlayerButtons()
{
for (int i = 0; i < pattern.size(); i++)
{
String pressed = readButtonPress();
if (!pressed.equals(pattern.get(i)))
{
return false;
}
}
return true;
}
// Blinks all 4 colours in random order
public static void blinkLEDsRandomOrder()
{
ArrayList<String> order = new ArrayList<>();
for (int i = 0; i < colours.length; i++)
{
order.add(colours[i]);
}
Collections.shuffle(order, dice);
for (int i = 0; i < order.size(); i++)
{
lightColour(order.get(i), 300);
}
}
// Time needed to move 30 cm at this speed
public static int armTimeMs(int speed)
{
double seconds = 30 / (cmPerSpeedSecond * speed);
return (int) (seconds * 1000);
}
// Robot version of celebrationDive()
public static void swiftCelebrationDive(int score)
{
int speed = diveSpeed(score);
int armTime = armTimeMs(speed);
blinkLEDsRandomOrder();
try
{
swiftBot.move(speed, speed, armTime);
swiftBot.move(turnSpeed, -turnSpeed, turnTime);
swiftBot.move(speed, speed, armTime);
}
catch (Exception e)
{
System.out.println("Movement error");
}
blinkLEDsRandomOrder();
}
public static void main(String[] args)
{
Scanner input = new Scanner(System.in);
int round = 1;
int score = 0;
boolean playing = true;
boolean quit = false;
System.out.println("Welcome to Simon Swift!");
if (useRobot)
{
setupSwiftBot();
System.out.println("Buttons: A = red, B = green, X = blue, Y = yellow");
readyFlash();
}
while (playing)
{
showStatus(round, score);
addRandomColour();
boolean correct;
if (useRobot)
{
showSequenceLEDs();
System.out.println("Your turn! Press the buttons in order.");
correct = checkPlayerButtons();
}
else
{
showPattern();
System.out.println("Your turn! Type the colours in order, one per line:");
correct = checkPlayer(input);
}
if (correct)
{
score++;
System.out.println("Correct!");
if (round % 5 == 0)
{
if (!askContinue(input))
{
quit = true;
playing = false;
}
}
if (playing)
{
round++;
}
}
else
{
playing = false;
}
}
if (quit)
{
System.out.println("See you again champ!");
}
else
{
System.out.println("Game Over!");
}
System.out.println("Final score: " + score + " | Last round: " + 
round);
if (score >= 5)
{
if (useRobot)
{
swiftCelebrationDive(score);
}
else
{
celebrationDive(score);
}
}
System.exit(0);
}
}