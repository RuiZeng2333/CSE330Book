package application;


public class UserNameRecognizer2 {
	/**
	 * <p> Title: FSM-translated UserNameRecognizer. </p>
	 * 
	 * <p> Description: A demonstration of the mechanical translation of Finite State Machine 
	 * diagram into an executable Java program using the UserName Recognizer. The code 
	 * detailed design is based on a while loop with a select list</p>
	 * 
	 * <p> Copyright: Lynn Robert Carter © 2024 </p>
	 * 
	 * @author Lynn Robert Carter
	 * 
	 * @version 1.00		2024-09-13	Initial baseline derived from the Even Recognizer
	 */

	/**********************************************************************************************
	 * 
	 * Result attributes to be used for GUI applications where a detailed error message and a 
	 * pointer to the character of the error will enhance the user experience.
	 * 
	 */

	public static String userNameRecognizerErrorMessage = "";		// The error message text
	public static String userNameRecognizerInput = "";				// The input being processed
	public static int userNameRecognizerIndexofError = -1;			// The index where the error was located
	private static int state = 0;						// The current state value
	private static int nextState = 0;					// The next state value
	private static boolean finalState = false;			// Is this state a final state?
	private static String inputLine = "";				// The input line
	private static char currentChar;					// The current character in the line
	private static int currentCharNdx;					// The index of the current character
	private static boolean running;						// The flag that specifies if the FSM is 
														// running
	private static int userNameSize = 0;			// A numeric value may not exceed 16 characters

	// Private method to display debugging data
	private static void displayDebuggingInfo() {
		// Display the current state of the FSM as part of an execution trace
		if (currentCharNdx >= inputLine.length())
			// display the line with the current state numbers aligned
			System.out.println(((state > 99) ? " " : (state > 9) ? "  " : "   ") + state + 
					((finalState) ? "       F   " : "           ") + "None");
		else
			System.out.println(((state > 99) ? " " : (state > 9) ? "  " : "   ") + state + 
					((finalState) ? "       F   " : "           ") + "  " + currentChar + " " + 
					((nextState > 99) ? "" : (nextState > 9) || (nextState == -1) ? "   " : "    ") + 
					nextState + "     " + userNameSize);
	}
	
	// Private method to move to the next character within the limits of the input line
	private static void moveToNextCharacter() {
		currentCharNdx++;
		if (currentCharNdx < inputLine.length())
			currentChar = inputLine.charAt(currentCharNdx);
		else {
			currentChar = ' ';
			running = false;
		}
	}

	/**********
	 * This method is a mechanical transformation of a Finite State Machine diagram into a Java
	 * method.
	 * 
	 * @param input		The input string for the Finite State Machine
	 * @return			An output string that is empty if every things is okay or it is a String
	 * 						with a helpful description of the error
	 */
	public static String checkForValidUserName(String input) {
		if(input.length() <= 0) return "";
		// The following are the local variable used to perform the Finite State Machine simulation
		state = 0;							// This is the FSM state number
		inputLine = input;					// Save the reference to the input line as a global
		currentCharNdx = 0;					// The index of the current character
		currentChar = input.charAt(0);		// The current character from the above indexed position

		// The Finite State Machines continues until the end of the input is reached or at some 
		// state the current character does not match any valid transition to a next state

		userNameRecognizerInput = input;		// Save a copy of the input
		running = true;						// Start the loop
		nextState = -1;						// There is no next state
		System.out.println("\nCurrent Final Input  Next  Date\nState   State Char  State  Size");
		
		// This is the place where semantic actions for a transition to the initial state occur
		
		// Reset the Date Value size
		userNameSize = 0;

		// The Finite State Machines continues until the end of the input is reached or at some 
		// state the current character does not match any valid transition to a next state
		while (running) {
			// The switch statement takes the execution to the code for the current state, where
			// that code sees whether or not the current character is valid to transition to a
			// next state
			switch (state) {
			case 0: 
				// State 0 has 1 valid transition that is addressed by an if statement.
				
				// The first character is checked against a-z. If any are matched
				// the FSM goes to state 1
				
				// if a-z -> State 1
				if (currentChar >= 'a' && currentChar <= 'z' ) {	// Check for 0-9
					nextState = 1;
					
					// Count the character
					userNameSize++;
				}
				// If it is none of those characters, the FSM halts
				else 
					running = false;
				
				// The execution of this state is finished
			break;
			
			case 1: 
				// State 1 has one valid transitions, a-z. Goes to state 2 if input is a-z. This checks the second letter. 

				
				//a-z -> State 1
				if (currentChar >= 'a' && currentChar <= 'z' ) { //checks for a-z
					nextState = 2;
					
					// Count the character
					userNameSize++;
				}
				// If it is none of those characters, the FSM halts
				else
					running = false;
				break;			
				
			case 2: 
				// State 2 deals with the third letter in the username a-z. 
				
				// a-z -> State 3 
				if (currentChar >= 'a' && currentChar <= 'z' ) {	// Check for a-z
					nextState = 3;
					
					// Count the odd digit
					userNameSize++;
				}
				// If it is none of those characters, the FSM halts
				else 
					running = false;

				// The execution of this state is finished
			break;
			case 3:
				//case 3 deals with the next character either being a letter or a number. If letter repeat on state 3 until number or ended or too long
				// a-z -> State 3 
				if (currentChar >= 'a' && currentChar <= 'z' ) {	// Check for a-z
					nextState = 3;
					
					// Count the odd digit
					userNameSize++;
					
					// If the size is larger than 16, the loop must stop
					if (userNameSize > 16) {
						running = false;
					}
				}
				else if (currentChar >= '0' && currentChar <= '9' ) {
					nextState = 4;
					// count the new digit
					userNameSize++;
					if (userNameSize > 16) {
						running = false;
					}
				}
				else {
					running = false;
					//shit broke
				}
			break;
			case 4: 
			//case with first number
			if (currentChar >= '0' && currentChar <= '9' ) {
				running = false;
				userNameSize++;
				if (userNameSize > 16) {
					running = false;
				}
			}
			else {
				running = false;
			}
			break;
		}
			if (running) {
				displayDebuggingInfo();
				// When the processing of a state has finished, the FSM proceeds to the next character
				// in the input and if there is one, it fetches that character and updates the 
				// currentChar.  If there is no next character the currentChar is set to a blank.
				moveToNextCharacter();

				// Move to the next state
				state = nextState;
				
				// Is the new state a final state?  If so, signal this fact.
				if (state == 3 || state == 4) finalState = true;

				// Ensure that one of the cases sets this to a valid value
				nextState = -1;
			}
			// Should the FSM get here, the loop starts again
	
		}
		displayDebuggingInfo();
		
		System.out.println("The loop has ended.");

		userNameRecognizerIndexofError = currentCharNdx;		// Copy the index of the current character;
		
		// When the FSM halts, we must determine if the situation is an error or not.  That depends
		// of the current state of the FSM and whether or not the whole string has been consumed.
		// This switch directs the execution to separate code for each of the FSM states and that
		// makes it possible for this code to display a very specific error message to improve the
		// user experience.
		userNameRecognizerErrorMessage = "\n*** ERROR *** ";
		System.out.print(" state=" + state + "; ");
		// The following code is a slight variation to support just console output.
		switch (state) {
		case 0:
			// State 0 is not a final state, so we can return a very specific error message
			userNameRecognizerIndexofError = currentCharNdx;		// Copy the index of the current character;
			userNameRecognizerErrorMessage += "A UserName must start with a-z.\n";
			return userNameRecognizerErrorMessage;

		case 1:
			userNameRecognizerIndexofError = currentCharNdx;
			userNameRecognizerErrorMessage += "A username's second character must be a-z.\n";
			return userNameRecognizerErrorMessage;
		case 2:
			// State 2 is not a final state, so we can return a very specific error message
			userNameRecognizerIndexofError = currentCharNdx;		// Copy the index of the current character;
			userNameRecognizerErrorMessage += "A username's third character must be a-z.\n";
			return userNameRecognizerErrorMessage;

		case 3:
			userNameRecognizerIndexofError = currentCharNdx;
			userNameRecognizerErrorMessage += "A username's 4th or later character must be a-z or 0-9.\n";
			return userNameRecognizerErrorMessage;
		case 4:
			if (!(currentChar >= '0' && currentChar <= '9' )) {
				userNameRecognizerIndexofError = currentCharNdx;
				userNameRecognizerErrorMessage += " A username's last character must be a number if the character before it was a number.\n";
				return userNameRecognizerErrorMessage;
			}
			else {
			// UserName is valid
				userNameRecognizerIndexofError = -1;
				userNameRecognizerErrorMessage = "";
				return userNameRecognizerErrorMessage;
			}
		default:
			// This is for the case where we have a state that is outside of the valid range.
			// This should not happen
			return "";
		}
	}

	
    // Test the FSM with valid and invalid usernames
    public static void main(String[] args) {
        // Test with a valid username
        String result = UserNameRecognizer2.checkForValidUserName("ruizeng12");
        if (result.isEmpty()) {
            System.out.println("Username is valid.");
        } else {
            System.out.println(result);  // Display the error message
        }

        // Test with an invalid username (too many characters)
        result = UserNameRecognizer2.checkForValidUserName("12345678901234567");
        if (result.isEmpty()) {
            System.out.println("Username is not valid.");
        } else {
            System.out.println(result);  // Display the error message
        }

        // Test with an invalid username (starting with a period)
        result = UserNameRecognizer2.checkForValidUserName("Avallon2333");
        if (result.isEmpty()) {
            System.out.println("Username is not valid.");
        } else {
            System.out.println(result);  // Display the error message
        }

        // Test with another valid username
        result = UserNameRecognizer2.checkForValidUserName("user_123");
        if (result.isEmpty()) {
            System.out.println("Username is not valid.");
        } else {
            System.out.println(result);  // Display the error message
        }
    }
}
