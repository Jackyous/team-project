package use_case.use_pet_item;

public class UsePetItemOutputData {
    private final String itemId;
    private final int quantityRemaining;
    private final int hunger;
    private final int happiness;
    private final int health;

    public UsePetItemOutputData(
            String itemId,
            int quantityRemaining,
            int hunger,
            int happiness,
            int health) {
        this.itemId = itemId;
        this.quantityRemaining = quantityRemaining;
        this.hunger = hunger;
        this.happiness = happiness;
        this.health = health;
    }

    public String getItemId() {
        return itemId;
    }

    public int getQuantityRemaining() {
        return quantityRemaining;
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
}