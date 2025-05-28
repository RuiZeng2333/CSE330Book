package application;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SearchJUnitTesting {

	
	@Test
	public void SN1() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("Title, Title B, Title C, ", databaseHelper.searchArticlesReturn("Title", "", "", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN2() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("Title B, ", databaseHelper.searchArticlesReturn("Title B", "", "", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN3() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("Title C, ", databaseHelper.searchArticlesReturn("Title", "group A", "", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Test
	public void SN4() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("", databaseHelper.searchArticlesReturn("Title", "group B", "", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN5() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("", databaseHelper.searchArticlesReturn("Test", "", "", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN6() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("Title, ", databaseHelper.searchArticlesReturn("Title", "", "special access", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN7() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("Title, Article D, ", databaseHelper.searchArticlesReturn("", "", "special access", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN8() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("Title, Title B, ", databaseHelper.searchArticlesReturn("", "", "admin", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN9() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("Title, Title B, Title C, Article D, ", databaseHelper.searchArticlesReturn("", "", "", ""));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void SN10() {
		try {
			DatabaseHelper databaseHelper = new DatabaseHelper();
			databaseHelper.connectToDatabase();
			assertEquals("", databaseHelper.searchArticlesReturn("Title", "group C", "special access", "admin"));
			databaseHelper.closeConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
