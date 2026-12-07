package use_case.frisbee_game;

import entity.Pet;

public interface FrisbeeGameDataAccessInterface {

    Pet findByOwnerUsername(String username);

    void save(Pet pet);
}