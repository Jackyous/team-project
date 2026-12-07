package data_access;

import entity.Pet;
import java.time.Instant;
import org.json.JSONObject;

/** Converts pet entities to and from their persisted JSON representation. */
public class PetJsonMapper {

  /** Serializes the pet, including its last attribute-update timestamp. */
  public static JSONObject toJson(Pet pet) {
    JSONObject json = new JSONObject();

    json.put("owner", pet.getOwnerUsername());
    json.put("name", pet.getName());
    json.put("species", pet.getSpecies().name());
    json.put("imageUrl", pet.getImageUrl());
    json.put("hunger", pet.getHunger());
    json.put("happiness", pet.getHappiness());
    json.put("health", pet.getHealth());
    json.put("lastUpdated", pet.getLastUpdated().toString());

    return json;
  }

  /** Restores a pet, using the current time if a legacy record has no timestamp. */
  public static Pet fromJson(JSONObject json) {
    Instant lastUpdated =
        json.has("lastUpdated") ? Instant.parse(json.getString("lastUpdated")) : Instant.now();

    return new Pet(
        json.getString("owner"),
        json.getString("name"),
        Pet.Species.valueOf(json.getString("species")),
        json.getString("imageUrl"),
        json.getInt("hunger"),
        json.getInt("happiness"),
        json.getInt("health"),
        lastUpdated);
  }
}
