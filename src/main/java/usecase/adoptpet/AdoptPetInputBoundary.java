package usecase.adoptpet;

/** Defines the operations available to request adopt pet. */
public interface AdoptPetInputBoundary {

  void execute(AdoptPetInputData inputData);
}
