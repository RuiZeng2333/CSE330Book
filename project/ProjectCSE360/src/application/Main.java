package application;
	
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.stage.Stage;
import application.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

public class Main extends Application
{
	private static final String FILE_PATH = "users.txt"; // File for storing users
	ArrayList<User> users = new ArrayList<User>();
	User currentUser;
	String username;
	String password;
	String roles;
	boolean usernameValid;
	boolean passwordValid;
	boolean validInviteCodes;
	boolean currAccAdminRole;
	boolean currAccTeamRole;
	boolean currAccStudentRole;
	
	//Login pages GUI elements
	GridPane screen = new GridPane();
	Button loginButton = new Button("login");
	Button createAccButton = new Button("create account");
	Label usernameLabel = new Label("username");
	Label passwordLabel = new Label("password");
	Label confirmLabel = new Label("confirm password");
	TextField usernameTF = new TextField();
	TextField passwordTF = new TextField();
	TextField confirmTF = new TextField();
	Label emailLabel = new Label("email");
	Label fNameLabel = new Label("first name");
	Label mNameLabel = new Label("middle name");
	Label lNameLabel = new Label("last name");
	Label prefNameLabel = new Label("preferred first name (optional)");
	TextField emailTF = new TextField();
	TextField fNameTF = new TextField();
	TextField mNameTF = new TextField();
	TextField lNameTF = new TextField();
	TextField prefNameTF = new TextField();
	Button finishAccButton = new Button("finish account");
	Button logoutButton = new Button("logout");
	Button listAccButton = new Button("list users");
	Button backToStartScreenButton = new Button("back");
	Label inviteCodeLabel = new Label("please enter your invite code below to get started!");
	Label inviteCodeInvalidLabel = new Label("invite code not recognized! Please try again");
	Button nextButton = new Button("next");
	TextField inviteCodeTF = new TextField();
	Label titleLabel = new Label("CSE 360 Help System");
	Label setUpAccLabel = new Label("first time logging in? Get started here!");
	Label reloggingInLabel = new Label("already set up your account? Log in here!");
	Button setUpAccButton = new Button("set up account");
	Button loginScreenButton = new Button("login");
	Label usernameRulesLabel = new Label("username must contain at least 4 characters, a-z or 0-9, and must start with at least 3 a-z characters");
	Label passwordRulesLabel = new Label("password must contain at least one upper case letter, at least one lower case letter, at least one numeric digit (0-9), at least one special character, and must be between 8 and 33 characters long");
	Label invalidUsernameErrorLabel = new Label("invalid username entered! Check the requirements and try again");
	Label invalidPasswordErrorLabel = new Label("invalid password entered! Check the requirements and try again");
	Label passwordConfirmMismatchErrorLabel = new Label("password and confirm password fields must match! Please try again");
	Label unrecognizedInfoErrorLabel = new Label("username or password entered not recognized! Please try again");
	Label invalidInviteCodesErrorLabel = new Label("cannot set invite codes to be blank! Please make them more secure!");
	
	//other various misc/shared GUI elements
	
	//strings for holding invite codes
	String adminInviteCode;
	String instructionalTeamMemberInviteCode;
	String studentInviteCode;
	
	//a user is created in the database to hold the above invite codes when application is shut down
	//IMPORTANT:
	//username: inviteCodes
	//password: empty
	//first name: admin invite code
	//middle name: instructional team member invite code
	//last name: student invite code
	
	//admin homescreen GUI elements
	Label adminInviteCodeLabel = new Label("admin invite code: ");
	Label instructionalTeamMemberInviteCodeLabel = new Label("instructional team member invite code: ");
	Label studentInviteCodeLabel = new Label("student invite code: ");
	TextField adminInviteCodeTF = new TextField();
	TextField instructionalTeamMemberInviteCodeTF = new TextField();
	TextField studentInviteCodeTF = new TextField();
	Button setCodesButton = new Button("set codes");
	Label currentCodesLabel = new Label("current invite codes: ");
	Label adminInviteCodeDisplayLabel = new Label("current admin invite code: ");
	Label instructionalTeamMemberInviteCodeDisplayLabel = new Label("current instructional team member invite code: ");
	Label studentInviteCodeDisplayLabel = new Label("current student invite code: ");
	Label currAdminInviteCodeLabel = new Label(adminInviteCode);
	Label currInstructionalTeamMemberInviteCodeLabel = new Label(instructionalTeamMemberInviteCode);
	Label currStudentInviteCodeLabel = new Label(studentInviteCode);
	Button editUsersButton = new Button("edit users");
	Button resetAccButton = new Button("reset account");
	Button deleteAccButton = new Button("delete account");
	Button addRoleButton = new Button("add role");
	Button backToHomeScreenButton = new Button("back");
	TextField enterUser = new TextField();
	TextField enterRole = new TextField();
	
	//strings for holding assessed skills
	String beginnerTopics;
	String intermediateTopics;
	String advancedTopics;
	String expertTopics;
	
	//string to hold students previous searches
	String pastSearches = "";
	
	//student homescreen GUI elements
	Button assessSkillsScreenButton = new Button("assess skills");
	Label topicLevelsLabel = new Label("self assessed skills:");
	Label beginnerTopicsLabel = new Label("beginner topics: ");
	Label intermediateTopicsLabel = new Label("intermediate topics: ");
	Label advancedTopicsLabel = new Label("advanced topics: ");
	Label expertTopicsLabel = new Label("expert topics: ");
	Label studentsBeginnerTopicsLabel = new Label(beginnerTopics);
	Label studentsIntermediateTopicsLabel = new Label(intermediateTopics);
	Label studentsAdvancedTopicsLabel = new Label(advancedTopics);
	Label studentsExpertTopicsLabel = new Label(beginnerTopics);

	//misc article GUI elements
	Button createArticle = new Button("create article");
	Button updateArticle = new Button("update article");
	Button viewArticle = new Button("view article");
	Button viewArticleByGroup = new Button("view by group");
	Button deleteArticle = new Button("delete article");
	TextField searchForTitle = new TextField();
	TextField searchForGroup = new TextField();
	TextField searchToFind = new TextField();
	TextField searchToDelete = new TextField();
	
	//GUI elements for adding an article
	Label enterTitle = new Label("enter article title");
	TextField titleField = new TextField();
	Label enterAuthors = new Label("enter authors");
	TextField authorField = new TextField();
	Label enterAbstract = new Label("enter abstract");
	TextField abstractField = new TextField();
	Label enterKeywords = new Label("enter keywords");
	TextField keywordsField = new TextField();
	Label enterBody = new Label("enter body");
	TextField bodyField = new TextField();
	Label enterReferences = new Label("enter references");
	TextField referencesField = new TextField();
	Button addArticle = new Button("add article");
	Button returnHome = new Button("return home");
	Label enterHeader = new Label("enter article header");
	TextField headerField = new TextField();
	Label enterLinks = new Label("enter links");
	TextField linksField = new TextField();
	Label enterGroup = new Label("enter group");
	TextField groupField = new TextField();
	Label enterPerms = new Label("enter permissions");
	TextField permsField = new TextField();
	
	//Article elements (used for editing/updating)
	String body;
	String title;
	String header;
	String authors;
	String articleAbstract;
	String keywords;
	String references;
	String links;
	String group;
	String perms;
	
	//Update article GUI elements
	Label updateTitle = new Label("enter article title");
	TextField updateTitleField = new TextField();
	Label updateAuthors = new Label("enter authors");
	TextField updateAuthorField = new TextField();
	Label updateAbstract = new Label("enter abstract");
	TextField updateAbstractField = new TextField();
	Label updateKeywords = new Label("enter keywords");
	TextField updateKeywordsField = new TextField();
	Label updateBody = new Label("enter body");
	TextField updateBodyField = new TextField();
	Label updateReferences = new Label("enter references");
	TextField updateReferencesField = new TextField();
	Button finalizeUpdates = new Button("confirm updates");
	Label updateHeader = new Label("enter header");
	TextField updateHeaderField = new TextField();
	Label updateLinks = new Label("enter links");
	TextField updateLinksField = new TextField();
	Label updateGroup = new Label("update group");
	TextField updateGroupField = new TextField();
	Label updatePerms = new Label("update permissions");
	TextField updatePermsField = new TextField();
	
	//Backup database GUI elements
	Button backupDatabase = new Button("backup Database to file");
	TextField backupDatabaseFileField = new TextField();
	Button backupDatabaseByGroup = new Button("backup group to file");
	TextField backupDatabaseGroupFileField = new TextField();
	TextField backupDatabaseGroupField = new TextField();
	Button restoreDatabase = new Button("restore Database from file");
	TextField restoreDatabaseFileField = new TextField();
	
	//Search screen GUI elements
	Button searchScreenButton = new Button("search");
	Button searchForPhraseButton = new Button("search");
	Label searchLabel = new Label("enter search term");
	Label searchGroupLabel = new Label("enter group to search or leave blank");
	Label searchPermsLabel = new Label("enter article permissions or leave blank");
	TextField searchPhraseField = new TextField();
	TextField searchGroupField = new TextField();
	TextField searchPermsField = new TextField();
	
	//Message team screen GUI elements
	Button messageTeamButton = new Button("message team");
	Label teamMessageScreenLabel = new Label("need help? Couldn't find something? Message you instructional team! (sending a message will include your prior searches for additional info!");
	Button sendMessageButton = new Button("send message");
	TextField teamMessageField = new TextField();
	TextField teamMemberUsernameField = new TextField();
	Label messageSentLabel = new Label("message sent!");
	
	//Assess skills screen GUI elements
	Button setTopicsButton = new Button("set");
	Label assessSkillsScreenLabel = new Label("enter topics in the fields below to set your comfort levels");
	Label enterBeginnerTopicsLabel = new Label("enter beginner topics:");
	Label enterIntermediateTopicsLabel = new Label("enter intermediate topics:");
	Label enterAdvancedTopicsLabel = new Label("enter advanced topics:");
	Label enterExpertTopicsLabel = new Label("enter expert topics:");
	TextField enterBeginnerTopicsField = new TextField();
	TextField enterIntermediateTopicsField = new TextField();
	TextField enterAdvancedTopicsField = new TextField();
	TextField enterExpertTopicsField = new TextField();
	
	
	
	public static void main(String[] args)
	{
		launch(args);
	}

	@Override
	public void start(Stage stage) throws Exception
	{	
		// Load users from file when the application starts
        users = loadUsersFromFile();
        DatabaseHelper databaseHelper = new DatabaseHelper();
        databaseHelper.connectToDatabase();
		
		Scene scene = new Scene(screen, 700, 600);
		stage.setScene(scene);
		
		//---------------BUTTONS---------------
		
		// define what happens when the button is pressed
		createAccButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event) 
			{
				createAccountScreenNoReset();
				
				// if username is valid
				if(UserNameRecognizer2.checkForValidUserName(usernameTF.getText()).equals(""))
				{
					username = usernameTF.getText();
					usernameValid = true;
				}
				else
				{
					screen.add(invalidUsernameErrorLabel, 1, 5);
					usernameValid = false;
				}
				
				// if password is valid
				if(PasswordEvaluator.evaluatePassword(passwordTF.getText()).equals(""))
				{
					password = passwordTF.getText();
					passwordValid = true;
				}
				else
				{
					screen.add(invalidPasswordErrorLabel, 1, 6);
					passwordValid = false;
				}
				
				// if the password is not entered twice
				if(!(password.equals(confirmTF.getText())))
				{
					screen.add(passwordConfirmMismatchErrorLabel, 1, 7);
				}
				
				if (password.equals(confirmTF.getText()) && passwordValid == true && usernameValid == true)
				{
					if(users.isEmpty())
					{
						currAccAdminRole = true;
					}
					
					users.add(new User(username, password));
					
					if(currAccAdminRole == true)
					{
						users.get(users.size() - 1).addRole("admin");
					}
					
					if(currAccTeamRole == true)
					{
						users.get(users.size() - 1).addRole("team member");
					}
					
					if(currAccStudentRole == true)
					{
						users.get(users.size() - 1).addRole("student");
					}
					
					loginScreen();
				}
			}
		});
		
		// define what happens when the button is pressed
		loginButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				username = usernameTF.getText();
				password = passwordTF.getText();
				
				if(findUser(username, password) >= 0)
				{
					currentUser = users.get(findUser(username, password));
					
					if (currentUser.isFirstLogin())
					{
						finishAccountScreen();
					}
					else
					{
						if(currentUser.getRoles().contains("admin"))
						{
							currAccAdminRole = true;
							adminHomeScreen();
						}
						else if(currentUser.getRoles().contains("team member"))
						{
							currAccTeamRole = true;
							teamMemberHomeScreen();
						}
						else if(currentUser.getRoles().contains("student"))
						{
							currAccStudentRole = true;
							studentHomeScreen();
						}
					}	
				}
				else
				{
					screen.add(unrecognizedInfoErrorLabel, 1, 2);
				}
			}
		});
		
		// define what happens when the button is pressed
		logoutButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				currAccAdminRole = false;
				currAccTeamRole = false;
				currAccStudentRole = false;
				startScreen();
			}
		});
		
		// define what happens when the button is pressed
		finishAccButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				users.get(findUser(username, password)).setInfo(emailTF.getText(), fNameTF.getText(), mNameTF.getText(), lNameTF.getText());
				currentUser = users.get(findUser(username, password));
				
				if(currentUser.getRoles().contains("admin"))
				{
					currAccAdminRole = true;
					adminHomeScreen();
				}
				else if(currentUser.getRoles().contains("team member"))
				{
					currAccTeamRole = true;
					teamMemberHomeScreen();
				}
				else if(currentUser.getRoles().contains("student"))
				{
					currAccStudentRole = true;
					studentHomeScreen();
				}
			}
		});
		
		// define what happens when the button is pressed
		listAccButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				for (int i = 0; i < users.size(); i++)
				{
					System.out.println("Username: " + users.get(i).getUsername());
					System.out.println("Name: " + users.get(i).getName());
					System.out.println("Roles: " + users.get(i).getRoles().toString());
					System.out.println();
				}
			}
		});
		
		// define what happens when the button is pressed
		backToStartScreenButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				startScreen();
			}
		});
		
		// define what happens when the button is pressed
		loginScreenButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				loginScreen();
			}
		});
		
		// define what happens when the button is pressed
		setUpAccButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				enterInviteCodeScreen();
			}
		});
		
		// define what happens when the button is pressed
		nextButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				currAccAdminRole = false;
				currAccTeamRole = false;
				currAccStudentRole = false;

				//setting invite codes to the saved invite codes in the user made to hold them
				if(findUser("inviteCodes") != -1)
				{
					adminInviteCode = users.get(findUser("inviteCodes")).getFirstName();
					instructionalTeamMemberInviteCode = users.get(findUser("inviteCodes")).getMiddleName();
					studentInviteCode = users.get(findUser("inviteCodes")).getLastName();
				}
				
				if(inviteCodeTF.getText().equals(adminInviteCode) ||
						inviteCodeTF.getText().equals(instructionalTeamMemberInviteCode) ||
						inviteCodeTF.getText().equals(studentInviteCode))
				{
					if(inviteCodeTF.getText().equals(adminInviteCode))
					{
						currAccAdminRole = true;
					}
					
					if(inviteCodeTF.getText().equals(instructionalTeamMemberInviteCode))
					{
						currAccTeamRole = true;
					}
					
					if(inviteCodeTF.getText().equals(studentInviteCode))
					{
						currAccStudentRole = true;
					}
					
					createAccountScreen();
				}
				else
				{
					screen.add(inviteCodeInvalidLabel, 0, 2);
				}
			}
		});
		
		// define what happens when the button is pressed
		setCodesButton.setOnAction(new EventHandler<ActionEvent>()
		{
			@Override
			public void handle(ActionEvent event)
			{
				validInviteCodes = true;
				
				if(!(adminInviteCodeTF.getText().equals("")))
				{
					adminInviteCode = adminInviteCodeTF.getText();
				}
				else
				{
					validInviteCodes = false;
				}
				
				if(!(instructionalTeamMemberInviteCodeTF.getText().equals("")))
				{
					instructionalTeamMemberInviteCode = instructionalTeamMemberInviteCodeTF.getText();
				}
				else
				{
					validInviteCodes = false;
				}
				
				if(!(studentInviteCodeTF.getText().equals("")))
				{
					studentInviteCode = studentInviteCodeTF.getText();
				}
				else
				{
					validInviteCodes = false;
				}
				
				adminInviteCodeTF.clear();
				instructionalTeamMemberInviteCodeTF.clear();
				studentInviteCodeTF.clear();
				
				if(validInviteCodes == true)
				{
					currAdminInviteCodeLabel.setText(adminInviteCode);
					currInstructionalTeamMemberInviteCodeLabel.setText(instructionalTeamMemberInviteCode);
					currStudentInviteCodeLabel.setText(studentInviteCode);
					
					//creating a new user in the database simply to hold the invite codes when application not running
					//IMPORTANT:
					//username: inviteCodes
					//password: empty
					//first name: admin invite code
					//middle name: instructional team member invite code
					//last name: student invite code
					if(findUser("inviteCodes") != -1)
					{
						users.get(findUser("inviteCodes")).setFirstName(adminInviteCode);
						users.get(findUser("inviteCodes")).setMiddleName(instructionalTeamMemberInviteCode);
						users.get(findUser("inviteCodes")).setLastName(studentInviteCode);
					}
					else
					{
						User inviteCodes = new User("inviteCodes", "");
						users.add(inviteCodes);
						
						users.get(findUser("inviteCodes")).setFirstName(adminInviteCode);
						users.get(findUser("inviteCodes")).setMiddleName(instructionalTeamMemberInviteCode);
						users.get(findUser("inviteCodes")).setLastName(studentInviteCode);
					}
				}
				else
				{
					screen.add(invalidInviteCodesErrorLabel, 1, 7);
				}
			}
		});
		
		// define what happens when the button is pressed
		editUsersButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				editUsersScreen();
			} 
		});
		
		// define what happens when the button is pressed
		deleteAccButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				int userIndex = findUser(enterUser.getText());
				
				if (userIndex >= 0)
				{
					users.remove(userIndex);
					adminHomeScreen();
				}
			} 
		});
		
		// define what happens when the button is pressed
		addRoleButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				int userIndex = findUser(enterUser.getText());
				
				if (userIndex >= 0)
				{
					users.get(userIndex).addRole(enterRole.getText());
					adminHomeScreen();
				}
			} 
		});
		
		// define what happens when the button is pressed
		resetAccButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				int userIndex = findUser(enterUser.getText());
				
				if (userIndex >= 0)
				{
					adminHomeScreen();
				}
			} 
		});
		
		// define what happens when the button is pressed
		backToHomeScreenButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				
				if(currAccAdminRole == true)
				{
					adminHomeScreen();
				}
				else if(currAccTeamRole == true)
				{
					teamMemberHomeScreen();
				}
				else if(currAccStudentRole == true)
				{
					studentHomeScreen();
				}
				
			} 
		});
		
		// define what happens when the button is pressed
		createArticle.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				createArticleScreen();
			}
		});
		
		// define what happens when the button is pressed
		addArticle.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				if (!databaseHelper.doesArticleExist(titleField.getText())) {
					try {
						databaseHelper.addArticle(titleField.getText(), headerField.getText(), authorField.getText(), abstractField.getText(), keywordsField.getText(), bodyField.getText(), referencesField.getText(), linksField.getText(), groupField.getText(), permsField.getText(), "mainSet");
					} catch (Exception e) {
						e.printStackTrace();
					}
					System.out.println("Article setup completed.");
				}
				else {
					System.out.println("Article already exists.");
				}
			}
		});		
		
		// define what happens when the button is pressed
		searchForTitle.focusedProperty().addListener((observable, oldvalue, newvalue) -> {
			if (newvalue) {
				if (searchForTitle.getText().isEmpty()) {
					searchForTitle.clear();
				}
			}
		});
		
		// define what happens when the button is pressed
		searchToFind.focusedProperty().addListener((observable, oldvalue, newvalue) -> {
			if (newvalue) {
				if (searchForTitle.getText().isEmpty()) {
					searchForTitle.clear();
				}
			}
		});
		
		// define what happens when the button is pressed
		searchToDelete.focusedProperty().addListener((observable, oldvalue, newvalue) -> {
			if (newvalue) {
				if (searchForTitle.getText().isEmpty()) {
					searchForTitle.clear();
				}
			}
		});

		// define what happens when the button is pressed
		updateArticle.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				if (databaseHelper.doesArticleExist(searchForTitle.getText())) {
					title = searchForTitle.getText();
					try {
						header = databaseHelper.getArticleHeaderByTitle(title);
						authors = databaseHelper.getArticleAuthorsByTitle(title);
						articleAbstract = databaseHelper.getArticleAbstractByTitle(title);
						keywords = databaseHelper.getArticleKeywordsByTitle(title);
						body = databaseHelper.getArticleBodyByTitle(title);
						references = databaseHelper.getArticleReferencesByTitle(title);
						links = databaseHelper.getArticleLinksByTitle(title);
						group = databaseHelper.getArticleGroupByTitle(title);
						perms = databaseHelper.getArticlePermsByTitle(title);
					} catch (Exception e) {
						e.printStackTrace();
					}
					
					updateArticleScreen();
					
				} else {
					System.out.println("Article doesn't exist");
				}
			}
		});
		
		// define what happens when the button is pressed
		finalizeUpdates.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				if(databaseHelper.doesArticleExist(title))
				{
					databaseHelper.deleteArticle(title);
				}
				
				try {
					databaseHelper.addArticle(updateTitleField.getText(), updateHeaderField.getText(), updateAuthorField.getText(), updateAbstractField.getText(), updateKeywordsField.getText(), updateBodyField.getText(), updateReferencesField.getText(), updateLinksField.getText(), updateGroupField.getText(), updatePermsField.getText(), "mainSet");
				} catch (Exception e) {
					e.printStackTrace();
				}
				
				System.out.print("Updated");
			}
		});
		
		// define what happens when the button is pressed
		returnHome.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				adminHomeScreen();
			}
		});
		
		// define what happens when the button is pressed
		deleteArticle.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				try {
					databaseHelper.deleteArticle(searchToDelete.getText());
				} catch (Exception e) {
					e.printStackTrace();
				}

			}
		});
		
		// define what happens when the button is pressed
		viewArticle.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				try {
					currentUser = users.get(findUser(username, password));
					
					roles = currentUser.getRoles().get(0);
					
					int i;
					for(i = 1; i < currentUser.getRoles().size(); i++)
					{
						roles = roles + ", " + currentUser.getRoles().get(i);
					}
					
					databaseHelper.displayArticleByTitle(searchToFind.getText(), roles);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		// define what happens when the button is pressed
		viewArticleByGroup.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				try {
					currentUser = users.get(findUser(username, password));
					
					roles = currentUser.getRoles().get(0);
					
					int i;
					for(i = 1; i < currentUser.getRoles().size(); i++)
					{
						roles = roles + ", " + currentUser.getRoles().get(i);
					}
					
					databaseHelper.displayArticlesByGroup(searchForGroup.getText(), roles);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		// define what happens when the button is pressed
		backupDatabase.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				try {
					databaseHelper.BackupDatabase(backupDatabaseFileField.getText());
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		// define what happens when the button is pressed
		backupDatabaseByGroup.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				try {
					databaseHelper.BackupDatabaseByGroup(backupDatabaseGroupFileField.getText(), backupDatabaseGroupField.getText());
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		// define what happens when the button is pressed
		restoreDatabase.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				try {
					databaseHelper.restoreDatabase(restoreDatabaseFileField.getText());
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		// define what happens when the button is pressed
		searchScreenButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				searchScreen();
			} 
		});
		
		// define what happens when the button is pressed
		searchForPhraseButton.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent arg0) {
				try {
					pastSearches = pastSearches + " \"" + searchPhraseField.getText() + "\"";
					
					currentUser = users.get(findUser(username, password));
					
					roles = currentUser.getRoles().get(0);
					
					int i;
					for(i = 1; i < currentUser.getRoles().size(); i++)
					{
						roles = roles + ", " + currentUser.getRoles().get(i);
					}
					
					databaseHelper.searchArticles(searchPhraseField.getText(), searchGroupField.getText(), searchPermsField.getText(), roles);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		// define what happens when the button is pressed
		messageTeamButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				messageTeamScreen();
			} 
		});
		
		// define what happens when the button is pressed
		sendMessageButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				if(findUser(teamMemberUsernameField.getText()) > -1)
				{
					String sentEmail = users.get(findUser(teamMemberUsernameField.getText())).getEmail();
					
					screen.add(messageSentLabel, 0, 3);
					
					System.out.println("\n\nEmail sent to: " + sentEmail);
					System.out.println("Prior searches included in email: " + pastSearches);
				}
			} 
		});
		
		// define what happens when the button is pressed
		assessSkillsScreenButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				assessSkillsScreen();
			} 
		});
		
		// define what happens when the button is pressed
		setTopicsButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent arg0) {
				beginnerTopics = enterBeginnerTopicsField.getText();
				intermediateTopics = enterIntermediateTopicsField.getText();
				advancedTopics = enterAdvancedTopicsField.getText();
				expertTopics = enterExpertTopicsField.getText();

				User currentUser = users.get(findUser(username, password));
				currentUser.setBeginnerTopics(beginnerTopics);
				currentUser.setIntermediateTopics(intermediateTopics);
				currentUser.setAdvancedTopics(advancedTopics);
				currentUser.setExpertTopics(expertTopics);
			} 
		});

		
		
		//---------------NON GUI FUNCTIONS---------------
		
		//take user to update article screen when 
				
		if (users.isEmpty())
		{
			createAccountScreen();
		}
		else
		{
			startScreen();
		}
		
		stage.show();	
		
		// Save users to file when the application closes
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            saveUsersToFile();
        }));
	}
	
	// Save users to a file
    private void saveUsersToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (User user : users) {
                writer.write(user.toString());
                writer.newLine();
            }
            System.out.println("Users saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }
	
	// Load users from a file
    private ArrayList<User> loadUsersFromFile() {
        ArrayList<User> loadedUsers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                loadedUsers.add(User.fromString(line));
            }
            System.out.println("Users loaded successfully.");
            
        } catch (FileNotFoundException e) {
            System.out.println("No users found, starting with an empty list.");
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
        return loadedUsers;
    }
	
    // return if the given username password combination is in the database
	public int findUser(String username, String password)
	{
		for (int i = 0; i < users.size(); i++)
		{
			User current = users.get(i);
			if (current.getUsername().equals(username) && current.getPassword().equals(password))
			{
				return i;
			}
		}
		return -1;
	}
	
	// return if the given username exists
	public int findUser(String username)
	{
		for (int i = 0; i < users.size(); i++)
		{
			User current = users.get(i);
			if (current.getUsername().equals(username))
			{
				return i;
			}
		}
		return -1;
	}
	
	
	
	//---------------SCREENS---------------
	
	// arrange GUI elements properly for this screen
	public void loginScreen()
	{
		screen.getChildren().clear();
		
		usernameTF.clear();
		passwordTF.clear();
		
		//placing GUI elements
		screen.add(usernameLabel, 0, 0);
		screen.add(passwordLabel, 0, 1);
		screen.add(usernameTF, 1, 0);
		screen.add(passwordTF, 1,1);
		screen.add(loginButton, 1, 3);
		screen.add(backToStartScreenButton, 1, 4);
	}
	
	// arrange GUI elements properly for this screen
	public void createAccountScreen()
	{
		screen.getChildren().clear();
		
		usernameTF.clear();
		passwordTF.clear();
		confirmTF.clear();
		
		//placing GUI elements
		screen.add(usernameRulesLabel, 1, 0);
		screen.add(usernameLabel, 0, 1);
		screen.add(passwordRulesLabel, 1, 2);
		screen.add(passwordLabel, 0, 3);
		screen.add(usernameTF, 1, 1);
		screen.add(passwordTF, 1, 3);
		screen.add(confirmLabel, 0, 4);
		screen.add(confirmTF, 1, 4);
		screen.add(createAccButton, 1, 8);
	}
	
	// arrange GUI elements properly for this screen
	public void createAccountScreenNoReset()
	{
		screen.getChildren().clear();

		//placing GUI elements
		screen.add(usernameRulesLabel, 1, 0);
		screen.add(usernameLabel, 0, 1);
		screen.add(passwordRulesLabel, 1, 2);
		screen.add(passwordLabel, 0, 3);
		screen.add(usernameTF, 1, 1);
		screen.add(passwordTF, 1, 3);
		screen.add(confirmLabel, 0, 4);
		screen.add(confirmTF, 1, 4);
		screen.add(createAccButton, 1, 8);
	}
	
	// arrange GUI elements properly for this screen
	public void finishAccountScreen()
	{
		screen.getChildren().clear();
		
		emailTF.clear();
		fNameTF.clear();
		prefNameTF.clear();
		mNameTF.clear();
		lNameTF.clear();

		//placing GUI elements
		screen.add(emailLabel, 0, 0);
		screen.add(fNameLabel, 0, 1);
		screen.add(prefNameLabel, 0, 2);
		screen.add(mNameLabel, 0, 3);
		screen.add(lNameLabel, 0, 4);
		screen.add(emailTF, 1, 0);
		screen.add(fNameTF, 1, 1);
		screen.add(prefNameTF, 1, 2);
		screen.add(mNameTF, 1, 3);
		screen.add(lNameTF, 1, 4);
		screen.add(finishAccButton, 1, 5);
	}
	
	// arrange GUI elements properly for this screen
	public void adminHomeScreen()
	{
		screen.getChildren().clear();
		
		//setting the correct invite codes for display by getting the info
		//from the user created to hold them
		if(findUser("inviteCodes") != -1)
		{
			currAdminInviteCodeLabel.setText(users.get(findUser("inviteCodes")).getFirstName());
			currInstructionalTeamMemberInviteCodeLabel.setText(users.get(findUser("inviteCodes")).getMiddleName());
			currStudentInviteCodeLabel.setText(users.get(findUser("inviteCodes")).getLastName());
			
			adminInviteCode = users.get(findUser("inviteCodes")).getFirstName();
			instructionalTeamMemberInviteCode = users.get(findUser("inviteCodes")).getMiddleName();
			studentInviteCode = users.get(findUser("inviteCodes")).getLastName();
		}
		
		//placing GUI elements
		screen.add(logoutButton, 0, 0);
		screen.add(listAccButton, 0, 1);
		
		adminInviteCodeTF.clear();
		instructionalTeamMemberInviteCodeTF.clear();
		studentInviteCodeTF.clear();
		
		screen.add(adminInviteCodeLabel, 0, 3);
		screen.add(adminInviteCodeTF, 1, 3);
		screen.add(instructionalTeamMemberInviteCodeLabel, 0, 4);
		screen.add(instructionalTeamMemberInviteCodeTF, 1, 4);
		screen.add(studentInviteCodeLabel, 0, 5);
		screen.add(studentInviteCodeTF, 1, 5);
		screen.add(setCodesButton, 1, 6);
		screen.add(currentCodesLabel, 0, 8);
		screen.add(adminInviteCodeDisplayLabel, 0, 9);
		screen.add(currAdminInviteCodeLabel, 1, 9);
		screen.add(instructionalTeamMemberInviteCodeDisplayLabel, 0, 10);
		screen.add(currInstructionalTeamMemberInviteCodeLabel, 1, 10);
		screen.add(studentInviteCodeDisplayLabel, 0, 11);
		screen.add(currStudentInviteCodeLabel, 1, 11);
		screen.add(editUsersButton, 0, 12);
		
		searchForTitle.clear();
		searchForTitle.setPromptText("Enter title");
		searchToFind.setPromptText("Enter title");
		searchForGroup.setPromptText("Enter group");
		searchToDelete.setPromptText("Enter title");
		
		screen.add(createArticle, 0, 14);
		screen.add(updateArticle, 0, 15);
		screen.add(viewArticle, 0, 16);
		screen.add(viewArticleByGroup, 0, 17);
		screen.add(deleteArticle, 0, 18);
		screen.add(searchForTitle, 1, 15);
		screen.add(searchToFind, 1, 16);
		screen.add(searchForGroup, 1, 17);
		screen.add(searchToDelete, 1, 18);

		backupDatabaseFileField.setPromptText("Enter file path");
		backupDatabaseGroupFileField.setPromptText("Enter file path");
		backupDatabaseGroupField.setPromptText("Enter group name");
		restoreDatabaseFileField.setPromptText("Enter file path");
		
		screen.add(backupDatabase, 0, 19);
		screen.add(backupDatabaseFileField, 1, 19);
		screen.add(backupDatabaseByGroup, 0, 20);
		screen.add(backupDatabaseGroupFileField, 1, 20);
		screen.add(backupDatabaseGroupField, 2, 20);
		screen.add(restoreDatabase, 0, 21);
		screen.add(restoreDatabaseFileField, 1, 21);
		screen.add(searchScreenButton, 0, 22);
	}
	
	// arrange GUI elements properly for this screen
	public void editUsersScreen()
	{
		screen.getChildren().clear();
		
		//placing GUI elements
		screen.add(new Label("enter user"), 0, 0);
		screen.add(enterUser, 1, 0);
		screen.add(addRoleButton, 1, 1);
		screen.add(enterRole, 0, 1);
		screen.add(resetAccButton, 0, 2);
		screen.add(deleteAccButton, 0, 3);
		screen.add(backToHomeScreenButton, 0, 4);
	}
	
	// arrange GUI elements properly for this screen
	public void teamMemberHomeScreen()
	{
		screen.getChildren().clear();
		
		//placing GUI elements
		screen.add(logoutButton, 0, 0);
		
		searchForTitle.setPromptText("Enter title");
		searchToFind.setPromptText("Enter title");
		searchForGroup.setPromptText("Enter group");
		searchToDelete.setPromptText("Enter title");
		
		screen.add(createArticle, 0, 14);
		screen.add(updateArticle, 0, 15);
		screen.add(viewArticle, 0, 16);
		screen.add(viewArticleByGroup, 0, 17);
		screen.add(deleteArticle, 0, 18);
		screen.add(searchForTitle, 1, 15);
		screen.add(searchToFind, 1, 16);
		screen.add(searchForGroup, 1, 17);
		screen.add(searchToDelete, 1, 18);

		backupDatabaseFileField.setPromptText("Enter file path");
		backupDatabaseGroupFileField.setPromptText("Enter file path");
		backupDatabaseGroupField.setPromptText("Enter group name");
		restoreDatabaseFileField.setPromptText("Enter file path");
		
		screen.add(backupDatabase, 0, 19);
		screen.add(backupDatabaseFileField, 1, 19);
		screen.add(backupDatabaseByGroup, 0, 20);
		screen.add(backupDatabaseGroupFileField, 1, 20);
		screen.add(backupDatabaseGroupField, 2, 20);
		screen.add(restoreDatabase, 0, 21);
		screen.add(restoreDatabaseFileField, 1, 21);
		screen.add(searchScreenButton, 0, 22);
	}
	
	// arrange GUI elements properly for this screen
	public void studentHomeScreen()
	{
		screen.getChildren().clear();
		screen.add(logoutButton, 0, 0);
		
		//retrieving current student's data to display skills
		User currentUser = users.get(findUser(username, password));
		studentsBeginnerTopicsLabel.setText(currentUser.getBeginnerTopics());
		studentsIntermediateTopicsLabel.setText(currentUser.getIntermediateTopics());
		studentsAdvancedTopicsLabel.setText(currentUser.getAdvancedTopics());
		studentsExpertTopicsLabel.setText(currentUser.getExpertTopics());
		
		beginnerTopics = currentUser.getBeginnerTopics();
		intermediateTopics = currentUser.getIntermediateTopics();
		advancedTopics = currentUser.getAdvancedTopics();
		expertTopics = currentUser.getExpertTopics();
		
		//placing GUI elements
		screen.add(topicLevelsLabel, 0, 1);
		screen.add(beginnerTopicsLabel, 0, 2);
		screen.add(studentsBeginnerTopicsLabel, 1, 2);
		screen.add(intermediateTopicsLabel, 0, 3);
		screen.add(studentsIntermediateTopicsLabel, 1, 3);
		screen.add(advancedTopicsLabel, 0, 4);
		screen.add(studentsAdvancedTopicsLabel, 1, 4);
		screen.add(expertTopicsLabel, 0, 5);
		screen.add(studentsExpertTopicsLabel, 1, 5);
		screen.add(assessSkillsScreenButton, 0, 6);
		screen.add(viewArticle, 0, 7);
		
		searchForTitle.setPromptText("Enter title");
		screen.add(searchToFind, 1, 7);
		screen.add(searchScreenButton, 0, 8);
		screen.add(messageTeamButton, 0, 9);
	}
	
	// arrange GUI elements properly for this screen
	public void assessSkillsScreen()
	{
		screen.getChildren().clear();

		enterBeginnerTopicsField.setText(beginnerTopics);
		enterIntermediateTopicsField.setText(intermediateTopics);
		enterAdvancedTopicsField.setText(advancedTopics);
		enterExpertTopicsField.setText(expertTopics);
		
		//placing GUI elements
		screen.add(assessSkillsScreenLabel, 0, 0);
		screen.add(enterBeginnerTopicsLabel, 0, 1);
		screen.add(enterIntermediateTopicsLabel, 0, 2);
		screen.add(enterAdvancedTopicsLabel, 0, 3);
		screen.add(enterExpertTopicsLabel, 0, 4);
		
		screen.add(enterBeginnerTopicsField, 1, 1);
		screen.add(enterIntermediateTopicsField, 1, 2);
		screen.add(enterAdvancedTopicsField, 1, 3);
		screen.add(enterExpertTopicsField, 1, 4);
		
		screen.add(setTopicsButton, 0, 5);
		screen.add(backToHomeScreenButton, 0, 6);
	}
	
	// arrange GUI elements properly for this screen
	public void enterInviteCodeScreen()
	{
		screen.getChildren().clear();
		
		inviteCodeTF.clear();
		
		//placing GUI elements
		screen.add(inviteCodeLabel, 0, 0);
		screen.add(inviteCodeTF, 0, 1);
		screen.add(nextButton, 0, 3);
		screen.add(backToStartScreenButton, 0, 4);
	}
	
	// arrange GUI elements properly for this screen
	public void startScreen()
	{
		screen.getChildren().clear();

		//placing GUI elements
		screen.add(titleLabel, 0, 0);
		screen.add(setUpAccLabel, 0, 2);
		screen.add(setUpAccButton, 0, 3);
		screen.add(reloggingInLabel, 0, 5);
		screen.add(loginScreenButton, 0, 6);
	}
	
	// arrange GUI elements properly for this screen
	public void createArticleScreen() {
		screen.getChildren().clear();

		titleField.clear();
		headerField.clear();
		authorField.clear();
		abstractField.clear();
		keywordsField.clear();
		bodyField.clear();
		referencesField.clear();
		linksField.clear();
		groupField.clear();
		permsField.clear();
		
		// placing GUI elements
		screen.add(enterTitle, 0, 0);
		screen.add(enterHeader, 0, 1);
		screen.add(enterAuthors, 0, 2);
		screen.add(enterAbstract, 0, 3);
		screen.add(enterKeywords, 0, 4);
		screen.add(enterBody, 0, 5);
		screen.add(enterReferences, 0, 6);
		screen.add(enterLinks, 0, 7);
		screen.add(enterGroup, 0, 8);
		screen.add(enterPerms, 0, 9);
		
		screen.add(titleField, 1, 0);
		screen.add(headerField, 1, 1);
		screen.add(authorField, 1, 2);
		screen.add(abstractField, 1, 3);
		screen.add(keywordsField, 1, 4);
		screen.add(bodyField, 1, 5);
		screen.add(referencesField, 1, 6);
		screen.add(linksField, 1, 7);
		screen.add(groupField, 1, 8);
		screen.add(permsField, 1, 9);
		
		screen.add(addArticle, 0, 10);
		screen.add(backToHomeScreenButton, 0, 11);
	}
	
	// arrange GUI elements properly for this screen
	public void updateArticleScreen() {
		screen.getChildren().clear();
		
		//placing GUI elements
		updateTitleField.setText(title);
		updateHeaderField.setText(header);
		updateAuthorField.setText(authors);
		updateAbstractField.setText(articleAbstract);
		updateKeywordsField.setText(keywords);
		updateBodyField.setText(body);
		updateReferencesField.setText(references);
		updateLinksField.setText(links);
		updateGroupField.setText(group);
		updatePermsField.setText(perms);
		
		screen.add(updateTitle, 0, 0);
		screen.add(updateHeader, 0, 1);
		screen.add(updateAuthors, 0, 2);
		screen.add(updateAbstract, 0, 3);
		screen.add(updateKeywords, 0, 4);
		screen.add(updateBody, 0, 5);
		screen.add(updateReferences, 0, 6);
		screen.add(updateLinks, 0, 7);
		screen.add(updateGroup, 0, 8);
		screen.add(updatePerms, 0, 9);
				
		screen.add(updateTitleField, 1, 0);
		screen.add(updateHeaderField, 1, 1);
		screen.add(updateAuthorField, 1, 2);
		screen.add(updateAbstractField, 1, 3);
		screen.add(updateKeywordsField, 1, 4);
		screen.add(updateBodyField, 1, 5);
		screen.add(updateReferencesField, 1, 6);
		screen.add(updateLinksField, 1, 7);
		screen.add(updateGroupField, 1, 8);
		screen.add(updatePermsField, 1, 9);
		
		screen.add(finalizeUpdates, 0, 10);
		screen.add(backToHomeScreenButton, 0, 11);
		
	}
	
	// arrange GUI elements properly for this screen
	public void searchScreen()
	{
		screen.getChildren().clear();
		
		searchPhraseField.clear();
		searchGroupField.clear();
		searchPermsField.clear();
		
		//placing GUI elements
		screen.add(searchLabel, 0, 0);
		screen.add(searchPhraseField, 1, 0);
		screen.add(searchForPhraseButton, 2, 0);
		screen.add(searchGroupLabel, 0, 1);
		screen.add(searchGroupField, 1, 1);
		screen.add(searchPermsLabel, 0, 2);
		screen.add(searchPermsField, 1, 2);
		screen.add(backToHomeScreenButton, 0, 3);
	}
	
	// arrange GUI elements properly for this screen
	public void messageTeamScreen()
	{
		screen.getChildren().clear();
		
		teamMessageField.clear();
		teamMemberUsernameField.clear();

		//placing GUI elements
		teamMessageField.setPromptText("enter your message");
		teamMemberUsernameField.setPromptText("enter username of team member to message");
		
		screen.add(teamMessageScreenLabel, 0, 0);
		screen.add(teamMessageField, 0, 1);
		screen.add(teamMemberUsernameField, 0, 2);
		screen.add(sendMessageButton, 0, 4);
		screen.add(backToHomeScreenButton, 0, 5);
	}
}