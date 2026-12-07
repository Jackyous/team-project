package usecase.usepetitem;

/** Defines how use pet item results are delivered to the presentation layer. */
public interface UsePetItemOutputBoundary {
  void prepareSuccessView(UsePetItemOutputData outputData);

  void prepareFailView(String errorMessage);
}
