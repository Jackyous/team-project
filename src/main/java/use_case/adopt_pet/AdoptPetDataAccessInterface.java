package use_case.adopt_pet;

import entity.Pet;

/** Defines the data operations required for adopt pet. */
public interface AdoptPetDataAccessInterface {

  Pet findByOwnerUsername(String username);

  void save(Pet pet);
}
