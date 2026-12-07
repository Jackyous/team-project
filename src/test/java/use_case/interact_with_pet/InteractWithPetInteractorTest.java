package use_case.interact_with_pet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import entity.Pet;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InteractWithPetInteractorTest {
  private Output output;

  @BeforeEach
  void setUp() {
    output = new Output();
  }

  @Test
  void showsSavedPetAndCurrentStats() {
    Pet pet =
        new Pet(
            "alice",
            "Miso",
            Pet.Species.CAT,
            "cat.png",
            7,
            3,
            8,
            Instant.parse("2026-11-30T12:00:00Z"));
    InteractWithPetInteractor interactor =
        new InteractWithPetInteractor(
            user -> {
              assertEquals("alice", user);
              return pet;
            },
            output);
    interactor.execute(new InteractWithPetInputData("alice"));
    assertNotNull(output.interaction);
    assertEquals("Miso", output.interaction.getPetName());
    assertEquals("CAT", output.interaction.getSpecies());
    assertEquals("cat.png", output.interaction.getImageUrl());
    assertEquals(7, output.interaction.getHunger());
    assertEquals(3, output.interaction.getHappiness());
    assertEquals(8, output.interaction.getHealth());
    assertNull(output.adoptionUser);
    assertNull(output.error);
  }

  @Test
  void directsUserWithoutPetToAdoption() {
    new InteractWithPetInteractor(user -> null, output)
        .execute(new InteractWithPetInputData("alice"));
    assertEquals("alice", output.adoptionUser);
    assertNull(output.interaction);
    assertNull(output.error);
  }

  @Test
  void rejectsMissingUserWithoutLookingUpPet() {
    new InteractWithPetInteractor(
            user -> {
              fail("No lookup should occur before login.");
              return null;
            },
            output)
        .execute(new InteractWithPetInputData(null));
    assertEquals("Please log in first.", output.error);
    assertNull(output.interaction);
    assertNull(output.adoptionUser);
  }

  @Test
  void readFailureDoesNotSendUserToAdoption() {
    new InteractWithPetInteractor(
            user -> {
              throw new UncheckedIOException(new IOException("unavailable"));
            },
            output)
        .execute(new InteractWithPetInputData("alice"));
    assertEquals("Could not load or update your pet. Please try again.", output.error);
    assertNull(output.interaction);
    assertNull(output.adoptionUser);
  }

  @Test
  void whitespaceAccountIsRejectedBeforeLookup() {
    new InteractWithPetInteractor(
            user -> {
              fail("Blank session must not access storage");
              return null;
            },
            output)
        .execute(new InteractWithPetInputData("  "));
    assertEquals("Please log in first.", output.error);
    assertNull(output.interaction);
    assertNull(output.adoptionUser);
  }

  private static class Output implements InteractWithPetOutputBoundary {
    String adoptionUser;
    InteractWithPetOutputData interaction;
    String error;

    @Override
    public void prepareAdoptionView(String username) {
      adoptionUser = username;
    }

    @Override
    public void prepareInteractionView(InteractWithPetOutputData data) {
      interaction = data;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}
