

package application;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.Base64;
import java.util.Scanner;
import java.util.ArrayList;

import org.bouncycastle.util.Arrays;

import application.EncryptionHelper;
import application.EncryptionUtils;

class DatabaseHelper {

	// JDBC driver name and database URL 
	static final String JDBC_DRIVER = "org.h2.Driver";   
	static final String DB_URL = "jdbc:h2:~/firstDatabase";  

	//  Database credentials 
	static final String USER = "sa"; 
	static final String PASS = ""; 

	private static Connection connection = null;
	private static Statement statement = null; 
	//	PreparedStatement pstmt
	
	private static EncryptionHelper encryptionHelper;
	
	public DatabaseHelper() throws Exception {
		encryptionHelper = new EncryptionHelper();
	}
	
	//connects to database
	public static void connectToDatabase() throws SQLException {
		try {
			Class.forName(JDBC_DRIVER); // Load the JDBC driver
			System.out.println("Connecting to database...");
			connection = DriverManager.getConnection(DB_URL, USER, PASS);
			statement = connection.createStatement(); 
			createTables();  // Create the necessary tables if they don't exist
		} catch (ClassNotFoundException e) {
			System.err.println("JDBC Driver not found: " + e.getMessage());
		}
	}
	
	//creates database tables if they don't exist
	private static void createTables() throws SQLException {
		String userTable = "CREATE TABLE IF NOT EXISTS cse360users ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "articleTitle VARCHAR(255) UNIQUE, "
				+ "encryptedarticleHeader VARCHAR(255), "
				+ "encryptedarticleAuthors VARCHAR(255), "
				+ "encryptedarticleAbstract VARCHAR(255), "
				+ "encryptedarticleKeywords VARCHAR(255), "
				+ "encryptedarticleBody VARCHAR(255), "
				+ "encryptedarticleReferences VARCHAR(255), "
				+ "encryptedarticleLinks VARCHAR(255), "
				+ "encryptedarticleGroup VARCHAR(255), "
				+ "encryptedarticlePerms VARCHAR(255), "
				+ "setStatus VARCHAR(20))";//mainSet or backupSet
		statement.execute(userTable);
	}

	// Check if the database is empty
	public boolean isDatabaseEmpty() throws SQLException {
		String query = "SELECT COUNT(*) AS count FROM cse360users";
		ResultSet resultSet = statement.executeQuery(query);
		if (resultSet.next()) {
			return resultSet.getInt("count") == 0;
		}
		return true;
	}
	
	//adds article to either mainSet or backupSet and encrypts sensitive info
	public void addArticle(String articleTitle, String articleHeader, String articleAuthors, String articleAbstract, String articleKeywords, String articleBody, String articleReferences, String articleLinks, String articleGroup, String articlePerms, String setStatus) throws Exception {
		String encryptedarticleHeader = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleHeader.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticleAuthors = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleAuthors.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticleAbstract = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleAbstract.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticleKeywords = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleKeywords.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticleBody = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleBody.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticleReferences = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleReferences.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticleLinks = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleLinks.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticleGroup = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articleGroup.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		String encryptedarticlePerms = Base64.getEncoder().encodeToString(
				encryptionHelper.encrypt(articlePerms.getBytes(), EncryptionUtils.getInitializationVector(articleTitle.toCharArray()))
		);
		
		//inserts article into database
		String insertUser = "INSERT INTO cse360users (articleTitle, encryptedarticleHeader, encryptedarticleAuthors, encryptedarticleAbstract, encryptedarticleKeywords, encryptedarticleBody, encryptedarticleReferences, encryptedarticleLinks, encryptedarticleGroup, encryptedarticlePerms, setStatus) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
			pstmt.setString(1, articleTitle);
			pstmt.setString(2, encryptedarticleHeader);
			pstmt.setString(3, encryptedarticleAuthors);
			pstmt.setString(4, encryptedarticleAbstract);
			pstmt.setString(5, encryptedarticleKeywords);
			pstmt.setString(6, encryptedarticleBody);
			pstmt.setString(7, encryptedarticleReferences);
			pstmt.setString(8, encryptedarticleLinks);
			pstmt.setString(9, encryptedarticleGroup);
			pstmt.setString(10, encryptedarticlePerms);
			pstmt.setString(11, setStatus);
			pstmt.executeUpdate();
		}
	}
	
	//deletes article from database
	public void deleteArticle(String articleTitle) {
		String query = "DELETE FROM cse360users WHERE articleTitle = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, articleTitle);
			pstmt.executeUpdate();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}
	//backs up article to database
	public void backupArticle(int articleID, String newTitle, String articleHeader, String articleAuthors, String articleAbstract, String articleKeywords, String articleBody, String articleReferences, String articleLinks, String articleGroup, String articlePerms) throws Exception {
		addArticle(newTitle, articleHeader, articleAuthors, articleAbstract, articleKeywords, articleBody, articleReferences, articleLinks, articleGroup, articlePerms, "backupSet");
	}
		
	//checks if article title exists
	public boolean doesArticleExist(String articleTitle) {
	    String query = "SELECT COUNT(*) FROM cse360users WHERE articleTitle = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        
	        pstmt.setString(1, articleTitle);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            // If the count is greater than 0, the user exists
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false; // If an error occurs, assume user doesn't exist
	}
	
	//shows all articles in a set. Program can be expanded to support multiple sets.
	public void displayAllArticles() throws Exception{
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql);
		while(rs.next()) { 
				int id  = rs.getInt("id"); 
				String  articleTitle = rs.getString("articleTitle"); 
				String encryptedarticleHeader = rs.getString("encryptedarticleHeader"); 
				char[] decryptedarticleHeader = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleHeader
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors"); 
				char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleAuthors
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract"); 
				char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleAbstract
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords"); 
				char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleKeywords
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleBody = rs.getString("encryptedarticleBody"); 
				char[] decryptedarticleBody = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleBody
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleReferences = rs.getString("encryptedarticleReferences"); 
				char[] decryptedarticleReferences = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleReferences
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleLinks = rs.getString("encryptedarticleLinks"); 
				char[] decryptedarticleLinks = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleLinks
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
				char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleGroup
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				
				// Display values
				System.out.println("==================================================");
				System.out.println();
				System.out.println();
				System.out.println("ID: " + id); 
				System.out.println("Title: " + articleTitle); 
				System.out.println();
				System.out.println("Authors: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleAuthors);
				System.out.println();
				System.out.println();
				System.out.println("articleHeader: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleHeader);
				System.out.println();
				System.out.println();
				System.out.println("articleAbstract: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleAbstract);
				System.out.println();
				System.out.println();
				System.out.println("articleKeywords: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleKeywords);
				System.out.println();
				System.out.println();
				System.out.println("articleBody: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleBody);
				System.out.println();
				System.out.println();
				System.out.println("articleReferences: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleReferences);
				System.out.println();
				System.out.println();
				System.out.println("articleLinks: ");
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleLinks);
				System.out.println();
				System.out.println();
				System.out.println("articleGroup: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleGroup);
				System.out.println();
				System.out.println();
				System.out.println();
				System.out.println("==================================================");
				//clears decrypted array 
				Arrays.fill(decryptedarticleHeader, '0');
				Arrays.fill(decryptedarticleAuthors, '0');
				Arrays.fill(decryptedarticleAbstract, '0');
				Arrays.fill(decryptedarticleKeywords, '0');
				Arrays.fill(decryptedarticleBody, '0');
				Arrays.fill(decryptedarticleReferences, '0');
				Arrays.fill(decryptedarticleLinks, '0');
				Arrays.fill(decryptedarticleGroup, '0');
		} 
	}
	
    //displays article by article ID
	public void displayArticleByTitle(String inputArticleTitle, String roles) throws Exception{
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql);
		while(rs.next()) { 

			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticlePerms = rs.getString("encryptedarticlePerms"); 
			char[] decryptedarticlePerms = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
									encryptedarticlePerms
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			
			if(inputArticleTitle.equals(articleTitle) && roles.contains(String.valueOf(decryptedarticlePerms)))
			{
				int id  = rs.getInt("id"); 
				String encryptedarticleHeader = rs.getString("encryptedarticleHeader"); 
				char[] decryptedarticleHeader = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleHeader
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors"); 
				char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleAuthors
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract"); 
				char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleAbstract
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords"); 
				char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleKeywords
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleBody = rs.getString("encryptedarticleBody"); 
				char[] decryptedarticleBody = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleBody
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleReferences = rs.getString("encryptedarticleReferences"); 
				char[] decryptedarticleReferences = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleReferences
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleLinks = rs.getString("encryptedarticleLinks"); 
				char[] decryptedarticleLinks = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleLinks
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
				char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleGroup
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				
				// Display values
				System.out.println("==================================================");
				System.out.println();
				System.out.println();
				System.out.println("ID: " + id); 
				System.out.println("Title: " + articleTitle); 
				System.out.println();
				System.out.println("Authors: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleAuthors);
				System.out.println();
				System.out.println();
				System.out.println("articleHeader: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleHeader);
				System.out.println();
				System.out.println();
				System.out.println("articleAbstract: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleAbstract);
				System.out.println();
				System.out.println();
				System.out.println("articleKeywords: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleKeywords);
				System.out.println();
				System.out.println();
				System.out.println("articleBody: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleBody);
				System.out.println();
				System.out.println();
				System.out.println("articleReferences: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleReferences);
				System.out.println();
				System.out.println();
				System.out.println("articleLinks: ");
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleLinks);
				System.out.println();
				System.out.println();
				System.out.println("articleGroup: "); 
				System.out.println();
				EncryptionUtils.printCharArray(decryptedarticleGroup);
				System.out.println();
				System.out.println();
				System.out.println();
				System.out.println("==================================================");
				//clears decrypted array 
				Arrays.fill(decryptedarticleHeader, '0');
				Arrays.fill(decryptedarticleAuthors, '0');
				Arrays.fill(decryptedarticleAbstract, '0');
				Arrays.fill(decryptedarticleKeywords, '0');
				Arrays.fill(decryptedarticleBody, '0');
				Arrays.fill(decryptedarticleReferences, '0');
				Arrays.fill(decryptedarticleLinks, '0');
				Arrays.fill(decryptedarticleGroup, '0');
			}
			else
			{
				Arrays.fill(decryptedarticlePerms, '0');
			}
		}
	}
	
	//displays articles by article Group
		public void displayArticlesByGroup(String articleGroup, String roles) throws Exception{
			String sql = "SELECT * FROM cse360users"; 
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);
			while(rs.next()) { 

				String  articleTitle = rs.getString("articleTitle"); 
				String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
				char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleGroup
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				
				String encryptedarticlePerms = rs.getString("encryptedarticlePerms"); 
				char[] decryptedarticlePerms = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticlePerms
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				
				if(articleGroup.equals(String.valueOf(decryptedarticleGroup)) && roles.contains(String.valueOf(decryptedarticlePerms)))
				{
					int id  = rs.getInt("id"); 
					String encryptedarticleHeader = rs.getString("encryptedarticleHeader"); 
					char[] decryptedarticleHeader = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleHeader
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors"); 
					char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleAuthors
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract"); 
					char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleAbstract
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords"); 
					char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleKeywords
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					String encryptedarticleBody = rs.getString("encryptedarticleBody"); 
					char[] decryptedarticleBody = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleBody
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					String encryptedarticleReferences = rs.getString("encryptedarticleReferences"); 
					char[] decryptedarticleReferences = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleReferences
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					String encryptedarticleLinks = rs.getString("encryptedarticleLinks"); 
					char[] decryptedarticleLinks = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleLinks
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					
					// Display values
					System.out.println("==================================================");
					System.out.println();
					System.out.println();
					System.out.println("ID: " + id); 
					System.out.println("Title: " + articleTitle); 
					System.out.println();
					System.out.println("Authors: "); 
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleAuthors);
					System.out.println();
					System.out.println();
					System.out.println("articleHeader: "); 
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleHeader);
					System.out.println();
					System.out.println();
					System.out.println("articleAbstract: "); 
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleAbstract);
					System.out.println();
					System.out.println();
					System.out.println("articleKeywords: "); 
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleKeywords);
					System.out.println();
					System.out.println();
					System.out.println("articleBody: "); 
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleBody);
					System.out.println();
					System.out.println();
					System.out.println("articleReferences: "); 
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleReferences);
					System.out.println();
					System.out.println();
					System.out.println("articleLinks: ");
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleLinks);
					System.out.println();
					System.out.println();
					System.out.println("articleGroup: "); 
					System.out.println();
					EncryptionUtils.printCharArray(decryptedarticleGroup);
					System.out.println();
					System.out.println();
					System.out.println();
					System.out.println("==================================================");
					//clears decrypted array 
					Arrays.fill(decryptedarticleHeader, '0');
					Arrays.fill(decryptedarticleAuthors, '0');
					Arrays.fill(decryptedarticleAbstract, '0');
					Arrays.fill(decryptedarticleKeywords, '0');
					Arrays.fill(decryptedarticleBody, '0');
					Arrays.fill(decryptedarticleReferences, '0');
					Arrays.fill(decryptedarticleLinks, '0');
					Arrays.fill(decryptedarticleGroup, '0');
				}
				else
				{
					Arrays.fill(decryptedarticleGroup, '0');
					Arrays.fill(decryptedarticlePerms, '0');
				}
			} 
		}
		
		//writes all articles found in the database to a file with given name
		public void BackupDatabase(String fileName) throws Exception{
			
			//creating the file with the given name
			try {
				File backUpFile = new File(fileName);
				backUpFile.createNewFile();
				
				//writing the database to the created file
				try {
					FileWriter writer = new FileWriter(backUpFile);
					
					//looping through all articles in database
					String sql = "SELECT * FROM cse360users"; 
					Statement stmt = connection.createStatement();
					ResultSet rs = stmt.executeQuery(sql); 

					while(rs.next()) { 
						writer.write(rs.getString("articleTitle"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleHeader"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleAuthors"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleAbstract"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleKeyWords"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleBody"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleReferences"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleLinks"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticleGroup"));
						writer.write("\n");
						writer.write(rs.getString("encryptedarticlePerms"));
						writer.write("\n");
					}
					
					writer.close();
					
				} catch(IOException e) {
					e.printStackTrace();
				}
				
			} catch(IOException e){
				e.printStackTrace();
			}
		}
		
		//writes all articles found in the database to a file with given name
				public void BackupDatabaseByGroup(String fileName, String articleGroup) throws Exception{
					
					//creating the file with the given name
					try {
						File backUpFile = new File(fileName);
						backUpFile.createNewFile();
						
						//writing the database to the created file
						try {
							FileWriter writer = new FileWriter(backUpFile);
							
							//looping through all articles in database
							String sql = "SELECT * FROM cse360users"; 
							Statement stmt = connection.createStatement();
							ResultSet rs = stmt.executeQuery(sql); 

							while(rs.next()) { 
								
								String  articleTitle = rs.getString("articleTitle"); 
								String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
								char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
										encryptionHelper.decrypt(
												Base64.getDecoder().decode(
														encryptedarticleGroup
												), 
												EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
										)	
								);
								
								if(articleGroup.equals(String.valueOf(decryptedarticleGroup)))	
								{
									writer.write(rs.getString("articleTitle"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleHeader"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleAuthors"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleAbstract"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleKeyWords"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleBody"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleReferences"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleLinks"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticleGroup"));
									writer.write("\n");
									writer.write(rs.getString("encryptedarticlePerms"));
									writer.write("\n");
								}

								Arrays.fill(decryptedarticleGroup, '0');
							}
							
							writer.close();
							
						} catch(IOException e) {
							e.printStackTrace();
						}
						
					} catch(IOException e){
						e.printStackTrace();
					}
				}
		
		//removes all existing articles in database and then fills database with articles from file
		public void restoreDatabase(String fileName) throws Exception{
			
			//open file reader to read file with given file
			try {
				File restoreFile = new File(fileName);
				Scanner reader = new Scanner(restoreFile);
				
				//clearing database
				String sql = "SELECT * FROM cse360users"; 
				Statement stmt = connection.createStatement();
				ResultSet rs = stmt.executeQuery(sql); 

				while(rs.next()) { 
					deleteArticle(rs.getString("articleTitle"));
				}
				
				//looping through file to read all contents and add them back into database
				while(reader.hasNextLine()) {
					
					//decrypting info stored in file to add back into database
					
					String articleTitle = reader.nextLine();
					String encryptedarticleHeader = reader.nextLine();
					String encryptedarticleAuthors = reader.nextLine();
					String encryptedarticleAbstract = reader.nextLine();
					String encryptedarticleKeyWords = reader.nextLine();
					String encryptedarticleBody = reader.nextLine();
					String encryptedarticleReferences = reader.nextLine();
					String encryptedarticleLinks = reader.nextLine();
					String encryptedarticleGroup = reader.nextLine();
					String encryptedarticlePerms = reader.nextLine();
					
					char[] decryptedarticleHeader = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleHeader
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleAuthors
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleAbstract
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticleKeyWords = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleKeyWords
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticleBody = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleBody
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticleReferences = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleReferences
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticleLinks = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleLinks
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticleGroup
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					char[] decryptedarticlePerms = EncryptionUtils.toCharArray(
							encryptionHelper.decrypt(
									Base64.getDecoder().decode(
											encryptedarticlePerms
									), 
									EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
							)	
					);
					
					String decryptedarticleHeaderStr = new String(decryptedarticleHeader);
					String decryptedarticleAuthorsStr = new String(decryptedarticleAuthors);
					String decryptedarticleAbstractStr = new String(decryptedarticleAbstract);
					String decryptedarticleKeyWordsStr = new String(decryptedarticleKeyWords);
					String decryptedarticleBodyStr = new String(decryptedarticleBody);
					String decryptedarticleReferencesStr = new String(decryptedarticleReferences);
					String decryptedarticleLinksStr = new String(decryptedarticleLinks);
					String decryptedarticleGroupStr = new String(decryptedarticleGroup);
					String decryptedarticlePermsStr = new String(decryptedarticlePerms);
					
					//adding article with decrypted info
					addArticle(articleTitle, decryptedarticleHeaderStr, decryptedarticleAuthorsStr, decryptedarticleAbstractStr, 
							decryptedarticleKeyWordsStr, decryptedarticleBodyStr, decryptedarticleReferencesStr,
							decryptedarticleLinksStr, decryptedarticleGroupStr, decryptedarticlePermsStr, "mainSet");
					
					//set char[]s to all 0s for security
					Arrays.fill(decryptedarticleHeader, '0');
					Arrays.fill(decryptedarticleAuthors, '0');
					Arrays.fill(decryptedarticleAbstract, '0');
					Arrays.fill(decryptedarticleKeyWords, '0');
					Arrays.fill(decryptedarticleBody, '0');
					Arrays.fill(decryptedarticleReferences, '0');
					Arrays.fill(decryptedarticleLinks, '0');
					Arrays.fill(decryptedarticleGroup, '0');
					Arrays.fill(decryptedarticlePerms, '0');
				}
				
				reader.close();
				
			} catch (FileNotFoundException e){
				e.printStackTrace();
			}
		}
	
	//gets article data by its ID
	public String[] getArticleByID(int articleID) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String  articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors"); 
			char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
									encryptedarticleAuthors
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (articleID == id) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleAuthors: "); 
				String decryptedarticleAuthorsString = new String(decryptedarticleAuthors);
				resultArray[1] = decryptedarticleAuthorsString;
				EncryptionUtils.printCharArray(decryptedarticleAuthors);
				String encryptedarticleHeader = rs.getString("encryptedarticleHeader"); 
				char[] decryptedarticleHeader = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleHeader
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract"); 
				char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleAbstract
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String decryptedarticleAbstractString = new String(decryptedarticleAbstract);
				resultArray[2] = decryptedarticleAbstractString;
				String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords"); 
				char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleKeywords
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String decryptedarticleKeywordsString = new String(decryptedarticleKeywords);
				resultArray[3] = decryptedarticleKeywordsString;
				String encryptedarticleBody = rs.getString("encryptedarticleBody"); 
				char[] decryptedarticleBody = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleBody
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String decryptedarticleBodyString = new String(decryptedarticleBody);
				resultArray[4] = decryptedarticleBodyString;
				String encryptedarticleReferences = rs.getString("encryptedarticleReferences"); 
				char[] decryptedarticleReferences = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleReferences
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleLinks = rs.getString("encryptedarticleLinks"); 
				char[] decryptedarticleLinks = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleLinks
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
				char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleGroup
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				System.out.print(", articleHeader: "); 
				EncryptionUtils.printCharArray(decryptedarticleHeader);
				System.out.print(", articleAbstract: "); 
				EncryptionUtils.printCharArray(decryptedarticleAbstract);
				System.out.print(", articleKeywords: "); 
				EncryptionUtils.printCharArray(decryptedarticleKeywords);
				System.out.print(", articleBody: "); 
				EncryptionUtils.printCharArray(decryptedarticleBody);
				System.out.print(", articleReferences: "); 
				EncryptionUtils.printCharArray(decryptedarticleReferences);
				System.out.print(", articleLinks: ");
				EncryptionUtils.printCharArray(decryptedarticleLinks);
				System.out.print(", articleGroup: "); 
				EncryptionUtils.printCharArray(decryptedarticleGroup);
				System.out.println();
				//clears decrypted array 
				Arrays.fill(decryptedarticleHeader, '0');
				Arrays.fill(decryptedarticleAuthors, '0');
				Arrays.fill(decryptedarticleAbstract, '0');
				Arrays.fill(decryptedarticleKeywords, '0');
				Arrays.fill(decryptedarticleBody, '0');
				Arrays.fill(decryptedarticleReferences, '0');
				Arrays.fill(decryptedarticleLinks, '0');
				Arrays.fill(decryptedarticleGroup, '0');
			}
		}
		return resultArray;
	}
	
	//gets article data by its title
	public String[] getArticleByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String  articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors"); 
			char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
									encryptedarticleAuthors
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleAuthors: "); 
				String decryptedarticleAuthorsString = new String(decryptedarticleAuthors);
				resultArray[1] = decryptedarticleAuthorsString;
				EncryptionUtils.printCharArray(decryptedarticleAuthors);
				String encryptedarticleHeader = rs.getString("encryptedarticleHeader"); 
				char[] decryptedarticleHeader = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleHeader
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract"); 
				char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleAbstract
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String decryptedarticleAbstractString = new String(decryptedarticleAbstract);
				resultArray[2] = decryptedarticleAbstractString;
				String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords"); 
				char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleKeywords
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String decryptedarticleKeywordsString = new String(decryptedarticleKeywords);
				resultArray[3] = decryptedarticleKeywordsString;
				String encryptedarticleBody = rs.getString("encryptedarticleBody"); 
				char[] decryptedarticleBody = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleBody
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String decryptedarticleBodyString = new String(decryptedarticleBody);
				resultArray[4] = decryptedarticleBodyString;
				String encryptedarticleReferences = rs.getString("encryptedarticleReferences"); 
				char[] decryptedarticleReferences = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleReferences
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleLinks = rs.getString("encryptedarticleLinks"); 
				char[] decryptedarticleLinks = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleLinks
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
				char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
						encryptionHelper.decrypt(
								Base64.getDecoder().decode(
										encryptedarticleGroup
								), 
								EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
						)	
				);
				System.out.print(", articleHeader: "); 
				EncryptionUtils.printCharArray(decryptedarticleHeader);
				System.out.print(", articleAbstract: "); 
				EncryptionUtils.printCharArray(decryptedarticleAbstract);
				System.out.print(", articleKeywords: "); 
				EncryptionUtils.printCharArray(decryptedarticleKeywords);
				System.out.print(", articleBody: "); 
				EncryptionUtils.printCharArray(decryptedarticleBody);
				System.out.print(", articleReferences: "); 
				EncryptionUtils.printCharArray(decryptedarticleReferences);
				System.out.print(", articleLinks: ");
				EncryptionUtils.printCharArray(decryptedarticleLinks);
				System.out.print(", articleGroup: "); 
				EncryptionUtils.printCharArray(decryptedarticleGroup);
				System.out.println();
				//clears decrypted array 
				Arrays.fill(decryptedarticleHeader, '0');
				Arrays.fill(decryptedarticleAuthors, '0');
				Arrays.fill(decryptedarticleAbstract, '0');
				Arrays.fill(decryptedarticleKeywords, '0');
				Arrays.fill(decryptedarticleBody, '0');
				Arrays.fill(decryptedarticleReferences, '0');
				Arrays.fill(decryptedarticleLinks, '0');
				Arrays.fill(decryptedarticleGroup, '0');
			}
		}
		return resultArray;
	}
	
	public String getArticleAuthorsByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors"); 
			char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
									encryptedarticleAuthors
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				System.out.print(", articleAuthors: "); 
				String decryptedarticleAuthorsString = new String(decryptedarticleAuthors);
				return decryptedarticleAuthorsString;
			}
		}
		return null;
	}
	
	public String getArticleAbstractByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract"); 
			char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleAbstract
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleAuthors: "); 
				String decryptedarticleAbstractString = new String(decryptedarticleAbstract);
				return decryptedarticleAbstractString;
			}
		}
		return null;
	}
	
	public String getArticleKeywordsByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords"); 
			char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleKeywords
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleAuthors: "); 
				String decryptedarticleKeywordsString = new String(decryptedarticleKeywords);
				return decryptedarticleKeywordsString;
			}
		}
		return null;
	}
	
	public String getArticleBodyByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleBody = rs.getString("encryptedarticleBody"); 
			char[] decryptedarticleBody = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleBody
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleAuthors: "); 
				String decryptedarticleBodyString = new String(decryptedarticleBody);
				return decryptedarticleBodyString;
			}
		}
		return null;
	}
	
	public String getArticleReferencesByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleReferences = rs.getString("encryptedarticleReferences"); 
			char[] decryptedarticleReferences = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleReferences
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleAuthors: "); 
				String decryptedarticleReferencesString = new String(decryptedarticleReferences);
				return decryptedarticleReferencesString;
			}
		}
		return null;
	}
	
	public String getArticleHeaderByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleHeader = rs.getString("encryptedarticleHeader"); 
			char[] decryptedarticleHeader = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleHeader
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleHeader: "); 
				String decryptedarticleHeaderString = new String(decryptedarticleHeader);
				return decryptedarticleHeaderString;
			}
		}
		return null;
	}
	
	public String getArticleLinksByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleLinks = rs.getString("encryptedarticleLinks"); 
			char[] decryptedarticleLinks = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleLinks
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleLinks: "); 
				String decryptedarticleLinksString = new String(decryptedarticleLinks);
				return decryptedarticleLinksString;
			}
		}
		return null;
	}
	
	public String getArticleGroupByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
			char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleGroup
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleGroup: "); 
				String decryptedarticleGroupString = new String(decryptedarticleGroup);
				return decryptedarticleGroupString;
			}
		}
		return null;
	}
	
	public String getArticlePermsByTitle(String inputarticleTitle) throws Exception{
		String[] resultArray = new String[7];
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 

		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticlePerms = rs.getString("encryptedarticlePerms"); 
			char[] decryptedarticlePerms = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticlePerms
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			// Display values 
			if (inputarticleTitle.equals(articleTitle)) {
				System.out.print("ID: " + id); 
				System.out.print(", articleTitle: " + articleTitle); 
				resultArray[0] = articleTitle;
				System.out.print(", articleGroup: "); 
				String decryptedarticlePermsString = new String(decryptedarticlePerms);
				return decryptedarticlePermsString;
			}
		}
		return null;
	}
	
	public void searchArticles(String searchPhrase, String group, String perms, String roles) throws Exception{
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 
		
		int beginnerResults = 0;
		int intermediateResults = 0;
		int advancedResults = 0;
		int expertResults = 0;
		
		System.out.println("\n\n=======================================================================");
		
		if(group.equals(""))
		{
			System.out.println("\n\nResults In Group: ALL");
		}
		else
		{
			System.out.println("\n\nResults In Group: " + group);
		}
		
		while(rs.next())
		{	
			String articleTitle = rs.getString("articleTitle");
			String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
			char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleGroup
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);

			String decryptedarticleGroupStr = String.valueOf(decryptedarticleGroup);
			
			if(decryptedarticleGroupStr.contains("beginner"))
			{
				beginnerResults += 1;
			}
			
			if(decryptedarticleGroupStr.contains("intermediate"))
			{
				intermediateResults += 1;
			}
			
			if(decryptedarticleGroupStr.contains("advanced"))
			{
				advancedResults += 1;
			}
			
			if(decryptedarticleGroupStr.contains("expert"))
			{
				expertResults += 1;
			}
		}
		
		System.out.println("\nBeginner Results: " + beginnerResults);
		System.out.println("Intermediate Results: " + intermediateResults);
		System.out.println("Advanced Results: " + advancedResults);
		System.out.println("Expert Results: " + expertResults);
		
		rs = stmt.executeQuery(sql);
		
		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String idStr = "" + id;
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticlePerms = rs.getString("encryptedarticlePerms"); 
			char[] decryptedarticlePerms = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticlePerms
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors");
			char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleAuthors
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract");
			char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleAbstract
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords");
			char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleKeywords
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleGroup = rs.getString("encryptedarticleGroup");
			char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleGroup
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			
			String decryptedarticleAuthorsStr = String.valueOf(decryptedarticleAuthors);
			String decryptedarticleAbstractStr = String.valueOf(decryptedarticleAbstract);
			String decryptedarticleKeywordsStr = String.valueOf(decryptedarticleKeywords);
			String decryptedarticleGroupStr = String.valueOf(decryptedarticleGroup);
			String decryptedarticlePermsStr = String.valueOf(decryptedarticlePerms);
			
			// Display values 
			if(decryptedarticleGroupStr.contains(group))
			{
				if(decryptedarticlePermsStr.contains(perms))
				{
					if (articleTitle.contains(searchPhrase) ||  
							idStr.contains(searchPhrase) ||
							decryptedarticleAuthorsStr.contains(searchPhrase) ||
							decryptedarticleAbstractStr.contains(searchPhrase) ||
							decryptedarticleKeywordsStr.contains(searchPhrase)) {
						System.out.print("\n\nID: " + id); 
						System.out.print("\narticleTitle:\n" + articleTitle);
						System.out.print("\n\narticleAuthors:\n" + decryptedarticleAuthorsStr);
						System.out.println("\n\narticleAbstract:\n" + decryptedarticleAbstractStr);
					}
				}
			}
			
			Arrays.fill(decryptedarticleAuthors, '0');
			Arrays.fill(decryptedarticleAbstract, '0');
			Arrays.fill(decryptedarticleKeywords, '0');
			Arrays.fill(decryptedarticleGroup, '0');
			Arrays.fill(decryptedarticlePerms, '0');
		}
	}
	
	//method only used for JUnit testing to ensure that only correct articles are being returned in search
	public static String searchArticlesReturn(String searchPhrase, String group, String perms, String roles) throws Exception{
		String sql = "SELECT * FROM cse360users"; 
		Statement stmt = connection.createStatement();
		ResultSet rs = stmt.executeQuery(sql); 
		
		String searchResults = "";
		
		int beginnerResults = 0;
		int intermediateResults = 0;
		int advancedResults = 0;
		int expertResults = 0;
		
		System.out.println("\n\n=======================================================================");
		
		if(group.equals(""))
		{
			System.out.println("\n\nResults In Group: ALL");
		}
		else
		{
			System.out.println("\n\nResults In Group: " + group);
		}
		
		while(rs.next())
		{	
			String articleTitle = rs.getString("articleTitle");
			String encryptedarticleGroup = rs.getString("encryptedarticleGroup"); 
			char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleGroup
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);

			String decryptedarticleGroupStr = String.valueOf(decryptedarticleGroup);
			
			if(decryptedarticleGroupStr.contains("beginner"))
			{
				beginnerResults += 1;
			}
			
			if(decryptedarticleGroupStr.contains("intermediate"))
			{
				intermediateResults += 1;
			}
			
			if(decryptedarticleGroupStr.contains("advanced"))
			{
				advancedResults += 1;
			}
			
			if(decryptedarticleGroupStr.contains("expert"))
			{
				expertResults += 1;
			}
		}
		
		System.out.println("\nBeginner Results: " + beginnerResults);
		System.out.println("Intermediate Results: " + intermediateResults);
		System.out.println("Advanced Results: " + advancedResults);
		System.out.println("Expert Results: " + expertResults);
		
		rs = stmt.executeQuery(sql);
		
		while(rs.next()) { 
			// Retrieve by column name 
			int id  = rs.getInt("id"); 
			String idStr = "" + id;
			String articleTitle = rs.getString("articleTitle"); 
			String encryptedarticlePerms = rs.getString("encryptedarticlePerms"); 
			char[] decryptedarticlePerms = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticlePerms
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleAuthors = rs.getString("encryptedarticleAuthors");
			char[] decryptedarticleAuthors = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleAuthors
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleAbstract = rs.getString("encryptedarticleAbstract");
			char[] decryptedarticleAbstract = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleAbstract
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleKeywords = rs.getString("encryptedarticleKeywords");
			char[] decryptedarticleKeywords = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleKeywords
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			String encryptedarticleGroup = rs.getString("encryptedarticleGroup");
			char[] decryptedarticleGroup = EncryptionUtils.toCharArray(
					encryptionHelper.decrypt(
							Base64.getDecoder().decode(
								encryptedarticleGroup
							), 
							EncryptionUtils.getInitializationVector(articleTitle.toCharArray())
					)	
			);
			
			String decryptedarticleAuthorsStr = String.valueOf(decryptedarticleAuthors);
			String decryptedarticleAbstractStr = String.valueOf(decryptedarticleAbstract);
			String decryptedarticleKeywordsStr = String.valueOf(decryptedarticleKeywords);
			String decryptedarticleGroupStr = String.valueOf(decryptedarticleGroup);
			String decryptedarticlePermsStr = String.valueOf(decryptedarticlePerms);
			
			// Display values 
			if(decryptedarticleGroupStr.contains(group))
			{
				if(decryptedarticlePermsStr.contains(perms))
				{
					if (articleTitle.contains(searchPhrase) ||  
							idStr.contains(searchPhrase) ||
							decryptedarticleAuthorsStr.contains(searchPhrase) ||
							decryptedarticleAbstractStr.contains(searchPhrase) ||
							decryptedarticleKeywordsStr.contains(searchPhrase)) {
						searchResults = searchResults + articleTitle + ", ";
						System.out.print("\n\nID: " + id); 
						System.out.print("\narticleTitle:\n" + articleTitle);
						System.out.print("\n\narticleAuthors:\n" + decryptedarticleAuthorsStr);
						System.out.println("\n\narticleAbstract:\n" + decryptedarticleAbstractStr);
					}
				}
			}
			
			Arrays.fill(decryptedarticleAuthors, '0');
			Arrays.fill(decryptedarticleAbstract, '0');
			Arrays.fill(decryptedarticleKeywords, '0');
			Arrays.fill(decryptedarticleGroup, '0');
			Arrays.fill(decryptedarticlePerms, '0');
		}
		
		return searchResults;
	}

	public void closeConnection() {
		try{ 
			if(statement!=null) statement.close(); 
		} catch(SQLException se2) { 
			se2.printStackTrace();
		} 
		try { 
			if(connection!=null) connection.close(); 
		} catch(SQLException se){ 
			se.printStackTrace(); 
		} 
	}
	
}
