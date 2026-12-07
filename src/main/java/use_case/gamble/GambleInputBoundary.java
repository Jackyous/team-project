package use_case.gamble;

public interface GambleInputBoundary {
    void load();
    void execute(GambleInputData input);
}
