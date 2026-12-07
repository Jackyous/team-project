package use_case.adopt_pet;

/** Defines the operations available to request adopt pet. */
public interface AdoptPetInputBoundary {

  void execute(AdoptPetInputData inputData);
}
