package use_case.use_pet_item;

import entity.Item;
import entity.Pet;

import java.io.UncheckedIOException;

public class UsePetItemInteractor implements UsePetItemInputBoundary {

    private final UsePetItemDataAccessInterface dataAccess;
    private final UsePetItemOutputBoundary presenter;

    public UsePetItemInteractor(
            UsePetItemDataAccessInterface dataAccess,
            UsePetItemOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(UsePetItemInputData inputData) {
        String username = inputData.getUsername();
        String itemId = inputData.getItemId();

        if (username == null || username.isBlank()) {
            presenter.prepareFailView("Please log in first.");
            return;
        }

        if (itemId == null || itemId.isBlank()) {
            presenter.prepareFailView("Please select an item.");
            return;
        }

        Pet pet;

        try {
            pet = dataAccess.findByOwnerUsername(username);
        }
        catch (UncheckedIOException | IllegalStateException exception) {
            presenter.prepareFailView(
                    "Could not update your pet's progress. Please try again.");
            return;
        }

        if (pet == null) {
            presenter.prepareFailView("Please adopt a pet first.");
            return;
        }

        Item item = dataAccess.findItemById(itemId);

        if (item == null) {
            presenter.prepareFailView("This item is not available.");
            return;
        }

        if (dataAccess.getPetItemQuantity(username, itemId) == 0) {
            presenter.prepareFailView("You do not own this item.");
            return;
        }

        switch (item.getType()) {
            case FOOD:
                if (pet.getHunger() == 0) {
                    presenter.prepareFailView("Your pet is already full.");
                    return;
                }
                pet.feed(item.getEffectAmount());
                break;

            case MEDICINE:
                if (pet.getHealth() == 10) {
                    presenter.prepareFailView(
                            "Your pet is already at full health.");
                    return;
                }
                pet.heal(item.getEffectAmount());
                break;

            default:
                presenter.prepareFailView("This item cannot be used.");
                return;
        }

        int quantityRemaining;

        try {
            quantityRemaining =
                    dataAccess.savePetAndConsumeItem(pet, itemId);
        }
        catch (IllegalArgumentException | IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }
        catch (UncheckedIOException exception) {
            presenter.prepareFailView(
                    "Could not save your pet. The item was not consumed.");
            return;
        }

        UsePetItemOutputData outputData = new UsePetItemOutputData(
                itemId,
                quantityRemaining,
                pet.getHunger(),
                pet.getHappiness(),
                pet.getHealth());

        presenter.prepareSuccessView(outputData);
    }
}