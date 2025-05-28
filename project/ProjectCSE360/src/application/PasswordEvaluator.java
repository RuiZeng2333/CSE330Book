package application;

/**
 * The PasswordEvaluator class is responsible for evaluating passwords to ensure they meet certain
 * security criteria, such as containing upper case letters, lower case letters, numeric digits, 
 * special characters, and being within a specified length range.
 */
public class PasswordEvaluator {
//intialise variables making sure found vals are false bc password hasn't been searched yet
	public static String passwordErrorMessage = "";
	public static String passwordInput = "";
	public static int passwordIndexofError = -1;
	public static boolean foundUpperCase = false;
	public static boolean foundLowerCase = false;
	public static boolean foundNumericDigit = false;
	public static boolean foundSpecialChar = false;
	public static boolean foundLongEnough = false;
	public static boolean foundShortEnough = false;
	private static String inputLine = "";
	private static char currentChar;
	private static int currentCharNdx;
	private static boolean running;
/**
     * Displays the current state of password evaluation, including the input, position of the character being evaluated, 
     * and the length of the password.
     */ 
	private static void displayInputState() {
		System.out.println(inputLine);
		System.out.println(inputLine.substring(0,currentCharNdx) + "?");
		System.out.println("The password size: " + inputLine.length() + "  |  The currentCharNdx: " + 
				currentCharNdx + "  |  The currentChar: \"" + currentChar + "\"");
	}
/**
     * Evaluates the input password to check for required security features such as containing
     * upper case letters, lower case letters, numeric digits, special characters, and ensuring 
     * the password length is between 8 and 32 characters.
     *
     * input the password input to be evaluated
     * return a string with error messages indicating which conditions were not satisfied, or an empty string if valid
     */
	public static String evaluatePassword(String input) {
		passwordErrorMessage = "";
		passwordIndexofError = 0;
		inputLine = input;
		currentCharNdx = 0;
		
		if(input.length() <= 0) return "*** Error *** The password is empty!";
		
		currentChar = input.charAt(0);		// The current character from the above indexed position
// found vals initially false before search is started
		passwordInput = input;
		foundUpperCase = false;
		foundLowerCase = false;	
		foundNumericDigit = false;
		foundSpecialChar = false;
		foundNumericDigit = false;
		foundLongEnough = false;
		foundShortEnough = false;
		running = true;

		while (running) {
			displayInputState();
			if (currentChar >= 'A' && currentChar <= 'Z') {
				System.out.println("Upper case letter found");
				foundUpperCase = true;
			} else if (currentChar >= 'a' && currentChar <= 'z') {
				System.out.println("Lower case letter found");
				foundLowerCase = true;
			} else if (currentChar >= '0' && currentChar <= '9') {
				System.out.println("Digit found");
				foundNumericDigit = true;
			} else if ("~`!@#$%^&*()_-+={}[]|\\:;\"'<>,.?/".indexOf(currentChar) >= 0) {
				System.out.println("Special character found");
				foundSpecialChar = true;
			} else {
				passwordIndexofError = currentCharNdx;
				return "*** Error *** An invalid character has been found!";
			}
			if (currentCharNdx >= 7) {
				System.out.println("At least 8 characters found");
				foundLongEnough = true;
			}
			if (inputLine.length() < 33) {
				System.out.println("Less than 33 characters found");
				foundShortEnough = true;
			}
			currentCharNdx++;
			if (currentCharNdx >= inputLine.length())
				running = false;
			else
				currentChar = input.charAt(currentCharNdx);
			
			System.out.println();
		}
//no issue found aka all needed features are present in string		
		String errMessage = "";
//upper case not found
		if (!foundUpperCase)
			errMessage += "Upper case; ";
//lower case not found
		if (!foundLowerCase)
			errMessage += "Lower case; ";
// numeric digit not found
		if (!foundNumericDigit)
			errMessage += "Numeric digits; ";
// special char not found	
		if (!foundSpecialChar)
			errMessage += "Special character; ";
//password not long enough	
		if (!foundLongEnough)
			errMessage += "Long Enough; ";
//password too long
		if (!foundShortEnough) {
			errMessage += "Too short; ";
		}
// no issues	
		if (errMessage == "")
			return "";
//save index of issue	
		passwordIndexofError = currentCharNdx;
		return errMessage + "conditions were not satisfied";

	}
}
