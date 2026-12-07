package use_case.gamble;

import entity.GambleOutcome;
import java.util.Objects;

/** Carries a generated gambling outcome and its optional image URL. */
public final class GambleDraw {
  private final GambleOutcome outcome;
  private final String imageUrl;

  public GambleDraw(GambleOutcome outcome, String imageUrl) {
    this.outcome = Objects.requireNonNull(outcome);
    this.imageUrl = imageUrl;
  }

  public GambleOutcome getOutcome() {
    return outcome;
  }

  public String getImageUrl() {
    return imageUrl;
  }
}
