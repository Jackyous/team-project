package use_case.use_pet_item;

public interface UsePetItemOutputBoundary {
    void prepareSuccessView(UsePetItemOutputData outputData);

    void prepareFailView(String errorMessage);
}