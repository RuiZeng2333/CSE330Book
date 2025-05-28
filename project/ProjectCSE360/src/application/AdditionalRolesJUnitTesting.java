package application;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AdditionalRolesJUnitTesting {

	User testUser;
	
	@Test
	public void SN1() {
		assertEquals("admin, ", testUser.addRoleReturn("admin"));
	}
	
	@Test
	public void SN2() {
		assertEquals("admin, instructional team member, ", testUser.addRoleReturn("instructional team member"));
	}
	
	@Test
	public void SN3() {
		assertEquals("admin, instructional team member, student, ", testUser.addRoleReturn("student"));
	}

	@Test
	public void SN4() {
		assertEquals("admin, instructional team member, student, test role, ", testUser.addRoleReturn("test role"));
	}
	
	@Test
	public void SN5() {
		assertEquals("admin, instructional team member, student, test role, test role 2, ", testUser.addRoleReturn("test role 2"));
	}

}
