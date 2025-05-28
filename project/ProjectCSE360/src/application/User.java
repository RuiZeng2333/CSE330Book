
package application;

import java.util.ArrayList;

/**
 * The User class represents a user entity with fields like username,
 * password, email, and name information. It includes functionalities to manage
 * user roles and check for first login status.
 */

public class User {
    private String username;
    private char[] password;
    private String email;
    private String firstName;
    private String middleName;
    private String lastName;
    private String preferredName;
    private String beginnerTopics;
    private String intermediateTopics;
    private String advancedTopics;
    private String expertTopics;
    private ArrayList<String> roleList = new ArrayList<>();
    private boolean firstLogin;

    /**
     * Constructor to create a User with a username and password.
     * 
     * @param username the username of the user
     * @param password the password of the user, stored as a {@code String}
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password.toCharArray(); // Store password as char[]
        beginnerTopics = "";
        intermediateTopics = "";
        advancedTopics = "";
        expertTopics = "";
        firstLogin = true; 
    }

    /**
     * Sets user information including email, first name, middle name, last name,
     * and preferred name.
     * 
     * @param email        the email of the user
     * @param firstName    the first name of the user
     * @param preferredName the preferred name of the user
     * @param middleName   the middle name of the user
     * @param lastName     the last name of the user
     */
    public void setInfo(String email, String firstName, String preferredName, String middleName, String lastName) {
        this.email = email;
        this.firstName = firstName;
        this.preferredName = preferredName;
        this.middleName = middleName;
        this.lastName = lastName;
        firstLogin = false;
    }

    /**
     * Sets user information with the preferred name being the same as the first name.
     * 
     * @param email      the email of the user
     * @param firstName  the first name of the user
     * @param middleName the middle name of the user
     * @param lastName   the last name of the user
     */
    public void setInfo(String email, String firstName, String middleName, String lastName) {
        this.email = email;
        this.firstName = firstName;
        this.preferredName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        firstLogin = false;
    }
    
    /**
     * Sets user beginner topics.
     * 
     * @param beginner      user's beginner topics
     */
    public void setBeginnerTopics(String beginner) {
        beginnerTopics = beginner;
    }
    
    /**
     * Sets user intermediate topics.
     * 
     * @param intermediate   user's intermediate topics
     */
    public void setIntermediateTopics(String intermediate) {
        intermediateTopics = intermediate;
    }
    
    /**
     * Sets user advanced topics.
     * 
     * @param advanced      user's advanced topics
     */
    public void setAdvancedTopics(String advanced) {
        advancedTopics = advanced;
    }
    
    /**
     * Sets user expert topics.
     * 
     * @param expert       user's beginner topics
     */
    public void setExpertTopics(String expert) {
        expertTopics = expert;
    }
    
    /**
     * returns user beginner topics.
     * 
     * @return the user's beginner topics
     */
    public String getBeginnerTopics() {
        return beginnerTopics;
    }
    
    /**
     * returns user intermediate topics.
     * 
     * @return the user's intermediate topics
     */
    public String getIntermediateTopics() {
        return intermediateTopics;
    }
    
    /**
     * returns user advanced topics.
     * 
     * @return the user's advanced topics
     */
    public String getAdvancedTopics() {
        return advancedTopics;
    }
    
    /**
     * returns user expert topics.
     * 
     * @return the user's expert topics
     */
    public String getExpertTopics() {
        return expertTopics;
    }

     /**
     * Returns the username of the user.
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }

   /**
     * Returns the user's password as a {@code String}.
     * 
     * @return the password
     */
    public String getPassword() {
        return new String(password); // Convert char[] to String
    }

    /**
     * Clears the user's password by overwriting each character with null character.
     */
    public void clearPassword() {
        for (int i = 0; i < this.password.length; i++) {
            this.password[i] = '\0'; 
        }
    }

    /**
     * Returns the preferred name of the user.
     * @return the preferred name
     */
    public String getName() {
        return preferredName;
    }
    
    /**
     * Returns the first name of the user.
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * Returns the middle name of the user.
     * @return the middle name
     */
    public String getMiddleName() {
        return middleName;
    }
    
    /**
     * Returns the last name of the user.
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * Sets the preferred name of the user.
     * @param name the preferred name
     */
    public void setName(String name) {
        preferredName = name;
    }
    
    /**
     * Sets the first name of the user.
     * @param name the first name
     */
    public void setFirstName(String name) {
        firstName = name;
    }
    
    /**
     * Sets the middle name of the user.
     * @param name the middle name
     */
    public void setMiddleName(String name) {
        middleName = name;
    }
    
    /**
     * Sets the last name of the user.
     * @param name the last name
     */
    public void setLastName(String name) {
        lastName = name;
    }
    
    /**
     * Returns the email of the user.
     * @return the email
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Sets the email of the user.
     * @param email the email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Adds a role to the user's role list.
     * @param role the role to add
     */
    public void addRole(String role) {
        roleList.add(role);
    }
    
    /**
     * Adds a role to the user's role list and returns role list as string (for JUnit testing only).
     * @param role the role to add
     */
    public String addRoleReturn(String role)
    {
    	roleList.add(role);
    	
    	String roleListStr = "";
        
        for(int i = 0; i < getRoles().size(); i++)
        {
        	roleListStr = roleListStr + getRoles().get(i) + ", ";
        }
        
        return roleListStr;
    }

    /**
     * Returns the list of roles assigned to the user.
     * 
     * @return an ArrayList<String> containing the roles
     */
    public ArrayList<String> getRoles() {
        return roleList;
    }

    /**
     * Checks if this is the user's first login.
     * 
     * @return true if it's the first login, false otherwise
     */
    public boolean isFirstLogin() {
        return firstLogin;
    }

    /**
     * Returns a String representation of the user's information.
     * 
     * @return a comma-separated String of user details
     */
    @Override
    public String toString() {
        StringBuilder roleString = new StringBuilder();
        for (String role : roleList) {
            roleString.append(role).append(",");
        }
        return username + "," + getPassword() + "," + email + "," + firstName + "," +
                middleName + "," + lastName + "," + preferredName + "," + beginnerTopics + ","
                + intermediateTopics + "," + advancedTopics + "," + expertTopics + ","
                + roleList.size() + "," + roleString;
    }

    // Given user information, return the corresponding User object
    public static User fromString(String userString) {
        String[] parts = userString.split(",");
        User user = new User(parts[0], parts[1]); 
        user.setEmail(parts[2]);
        user.setFirstName(parts[3]);
        user.setMiddleName(parts[4]);
        user.setLastName(parts[5]);
        user.setName(parts[6]);
        user.setBeginnerTopics(parts[7]);
        user.setIntermediateTopics(parts[8]);
        user.setAdvancedTopics(parts[9]);
        user.setExpertTopics(parts[10]);
        int roleNum = Integer.parseInt(parts[11]);
        for (int i = 0; i < roleNum; i++) {
            user.addRole(parts[i + 12]); 
        }
        return user;
    }
}
