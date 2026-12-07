package usecase.frisbeegame;

import entity.Pet;

/** Defines the data operations required for frisbee game. */
public interface FrisbeeGameDataAccessInterface {

  Pet findByOwnerUsername(String username);

  void save(Pet pet);
}
