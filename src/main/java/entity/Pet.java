package entity;

import java.time.Duration;
import java.time.Instant;

/** Stores an adopted pet and applies care actions and time-based attribute changes. */
public class Pet {

  /** Species available when adopting a pet. */
  public enum Species {
    DOG,
    CAT
  }

  private final String owner;
  private final String name;
  private final Species species;
  private final String picturesUrl;
  private int hunger;
  private int happiness;
  private int health;
  private Instant lastUpdated;

  public Pet(String owner, String name, Species species, String imageUrl) {
    this(owner, name, species, imageUrl, 5, 5, 10);
  }

  public Pet(
      String owner,
      String name,
      Species species,
      String imageUrl,
      int hunger,
      int happiness,
      int health) {
    this(owner, name, species, imageUrl, hunger, happiness, health, Instant.now());
  }

  /** Creates a pet with the supplied configuration. */
  public Pet(
      String owner,
      String name,
      Species species,
      String imageUrl,
      int hunger,
      int happiness,
      int health,
      Instant lastUpdated) {

    if (hunger < 0 || hunger > 10 || happiness < 0 || happiness > 10 || health < 0 || health > 10) {
      throw new IllegalArgumentException("Pet stats must be between 0 and 10.");
    }

    if (lastUpdated == null) {
      throw new IllegalArgumentException("Last updated time is required.");
    }

    this.owner = owner;
    this.name = name;
    this.species = species;
    this.picturesUrl = imageUrl;
    this.hunger = hunger;
    this.happiness = happiness;
    this.health = health;
    this.lastUpdated = lastUpdated;
  }

  public int getHunger() {
    return hunger;
  }

  public int getHappiness() {
    return happiness;
  }

  public int getHealth() {
    return health;
  }

  public void feed(int amount) {
    requirePositive(amount);
    hunger -= Math.min(amount, hunger);
  }

  public void play(int amount) {
    requirePositive(amount);
    happiness += Math.min(amount, 10 - happiness);
  }

  public void heal(int amount) {
    requirePositive(amount);
    health += Math.min(amount, 10 - health);
  }

  private void requirePositive(int amount) {
    if (amount <= 0) {
      throw new IllegalArgumentException("The amount must be positive.");
    }
  }

  public String getOwnerUsername() {
    return owner;
  }

  public String getName() {
    return name;
  }

  public Species getSpecies() {
    return species;
  }

  public String getImageUrl() {
    return picturesUrl;
  }

  public Instant getLastUpdated() {
    return lastUpdated;
  }

  /** Applies completed decay intervals and returns whether the pet changed. */
  public boolean updateStats(Instant now) {
    if (now == null) {
      throw new IllegalArgumentException("Current time is required.");
    }

    if (now.isBefore(lastUpdated)) {
      return false;
    }

    long intervals = Duration.between(lastUpdated, now).toHours() / 2;

    if (intervals == 0) {
      return false;
    }

    int change = (int) Math.min(intervals, 10L);

    hunger += Math.min(change, 10 - hunger);
    happiness -= Math.min(change, happiness);
    health -= Math.min(change, health);

    lastUpdated = lastUpdated.plus(Duration.ofHours(intervals * 2));

    return true;
  }
}
