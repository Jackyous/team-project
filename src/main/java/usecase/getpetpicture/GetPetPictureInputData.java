package usecase.getpetpicture;

/** Carries the input values for get pet picture. */
public class GetPetPictureInputData {

  private final String species;

  public GetPetPictureInputData(String species) {
    this.species = species;
  }

  public String getSpecies() {
    return species;
  }
}
