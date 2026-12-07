package use_case.interact_with_pet;

import entity.Pet;
import java.io.UncheckedIOException;

public class InteractWithPetInteractor
        implements InteractWithPetInputBoundary {

    private final PetDataAccessInterface petDataAccess;
    private final InteractWithPetOutputBoundary presenter;

    public InteractWithPetInteractor(
            PetDataAccessInterface petDataAccess,
            InteractWithPetOutputBoundary presenter) {
        this.petDataAccess = petDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(InteractWithPetInputData inputData) {
        String username = inputData.getUsername();

        if (username == null || username.isBlank()) {
            presenter.prepareFailView("Please log in first.");
            return;
        }

        Pet pet;

        try {
            pet = petDataAccess.findByOwnerUsername(username);
        }
        catch (UncheckedIOException | IllegalStateException exception) {
            presenter.prepareFailView(
                    "Could not load or update your pet. Please try again.");
            return;
        }

        if (pet == null) {
            presenter.prepareAdoptionView(username);
            return;
        }

        InteractWithPetOutputData outputData =
                new InteractWithPetOutputData(
                        pet.getName(),
                        pet.getSpecies().name(),
                        pet.getImageUrl(),
                        pet.getHunger(),
                        pet.getHappiness(),
                        pet.getHealth());

        presenter.prepareInteractionView(outputData);
    }
}