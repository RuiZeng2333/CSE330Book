package application;

import java.util.ArrayList;

/**
 * The UserTestingAutomation class is responsible for automating tests on the User class.
 * It performs various tests such as checking username, password, roles, and user information.
 * The output of the tests is printed to the console.
 */
public class UserTestingAutomation {
	
	/**
     * The main function performs automated testing on the User class. 
     * It creates a User object, tests various attributes (username, password, roles, and user info), 
     * and prints the results.
     */
	public static void main(String args[])
	{
		//user object to use for testing within main function
		User testUser = new User("", "");
		
		System.out.println("-----------------------------------------------");
		System.out.println("User Testing Automation:\n");
		
		//comparing testUser's password to expected password
		System.out.println("\nTest User Password: " + testUser.getPassword());
		System.out.println("Expected Password: " + "");
		
		//comparing testUser's user name to expected user name
		System.out.println("\nTest User User Name: " + testUser.getUsername());
		System.out.println("Expected User Name: " + "");
		
		//setting testUser's info to be new info
		testUser = new User("username", "password");
		
		//comparing testUser's password to expected password
		System.out.println("\nTest User Password: " + testUser.getPassword());
		System.out.println("Expected Password: " + "password");
				
		//comparing testUser's user name to expected user name
		System.out.println("\nTest User User Name: " + testUser.getUsername());
		System.out.println("Expected User Name: " + "username");
		
		//setting testUser's info to be new info
		testUser = new User("", "password");
				
		//comparing testUser's password to expected password
		System.out.println("\nTest User Password: " + testUser.getPassword());
		System.out.println("Expected Password: " + "password");
						
		//comparing testUser's user name to expected user name
		System.out.println("\nTest User User Name: " + testUser.getUsername());
		System.out.println("Expected User Name: " + "");
		
		//setting testUser's info to be new info
		testUser = new User("username", "");
				
		//comparing testUser's password to expected password
		System.out.println("\nTest User Password: " + testUser.getPassword());
		System.out.println("Expected Password: " + "");
						
		//comparing testUser's user name to expected user name
		System.out.println("\nTest User User Name: " + testUser.getUsername());
		System.out.println("Expected User Name: " + "username");
		
		//new testing phase
		System.out.println("\n-----------------------------------------------");
		System.out.println("Testing User Roles:\n");
		
		//setting testUser's info to be new info
		testUser = new User("username", "password");
		testUser.addRole("admin");
		
		//comparing testUser's password to expected password
		System.out.println("\nTest User Password: " + testUser.getPassword());
		System.out.println("Expected Password: " + "password");
								
		//comparing testUser's user name to expected user name
		System.out.println("\nTest User User Name: " + testUser.getUsername());
		System.out.println("Expected User Name: " + "username");
		
		//comparing testUser's roles to expected roles
		if(testUser.getRoles().contains("admin"))
		{
			System.out.println("\nTest User Has Expected Roles");
		}
		else
		{
			System.out.println("\nTest User DOSE NOT HAVE Expected Roles");
		}
		
		//setting testUser's info to be new info
		testUser.addRole("student");
		
		//comparing testUser's roles to expected roles
		if(testUser.getRoles().contains("student"))
		{
			System.out.println("\nTest User Has Expected Roles");
		}
		else
		{
			System.out.println("\nTest User DOSE NOT HAVE Expected Roles");
		}
		
		//comparing testUser's roles to expected roles
		if(testUser.getRoles().contains("student") && testUser.getRoles().contains("admin"))
		{
			System.out.println("\nTest User Has Expected Roles");
		}
		else
		{
			System.out.println("\nTest User DOSE NOT HAVE Expected Roles");
		}
		
		//new testing phase
		System.out.println("\n-----------------------------------------------");
		System.out.println("Testing User Information:\n");
		
		//setting user info
		testUser.setInfo("email", "firstName", "middleName", "lastName");
		
		//comparing user info to expected info
		System.out.println("\nTest User Info: " + testUser.toString());
		System.out.println("Expected User Info: username,[C@51efea79,email,firstName,middleName,lastName,firstName,2,admin,student,");
		
		
		//end of testing
		System.out.println("\n\nUser Automated Testing Complete!");
		System.out.println("-----------------------------------------------\n\n");
	}
}
