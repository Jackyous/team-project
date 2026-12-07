package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UserFactoryTest {
  @Test
  void createsIndependentUsersWithoutChangingCredentials() {
    UserFactory factory = new UserFactory();
    User alice = factory.create("alice", "p@ss word");
    User bob = factory.create("bob", "another-password");
    assertNotSame(alice, bob);
    assertEquals("alice", alice.getName());
    assertEquals("p@ss word", alice.getPassword());
    assertEquals("bob", bob.getName());
    assertEquals("another-password", bob.getPassword());
  }

  @Test
  void enforcesEntityEmptyCredentialRules() {
    UserFactory factory = new UserFactory();
    assertEquals(
        "Username cannot be empty",
        assertThrows(IllegalArgumentException.class, () -> factory.create("", "password"))
            .getMessage());
    assertEquals(
        "Password cannot be empty",
        assertThrows(IllegalArgumentException.class, () -> factory.create("alice", ""))
            .getMessage());
  }
}
