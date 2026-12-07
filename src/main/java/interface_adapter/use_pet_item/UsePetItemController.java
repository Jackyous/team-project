package interface_adapter.use_pet_item;

import use_case.use_pet_item.UsePetItemInputBoundary;
import use_case.use_pet_item.UsePetItemInputData;

public class UsePetItemController {
    private final UsePetItemInputBoundary interactor;

    public UsePetItemController(UsePetItemInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String username, String itemId) {
        UsePetItemInputData inputData =
                new UsePetItemInputData(username, itemId);

        interactor.execute(inputData);
    }
}