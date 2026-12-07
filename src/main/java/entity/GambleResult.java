package entity;

/** One complete round, ready to commit in a single balance update. */
public final class GambleResult {
    private final GambleBet bet;
    private final GambleOutcome outcome;
    private final int before;
    private final int after;
    private final int payout;
    private final int penalty;

    GambleResult(GambleBet bet, GambleOutcome outcome, int before, int after, int payout, int penalty) {
        this.bet = bet;
        this.outcome = outcome;
        this.before = before;
        this.after = after;
        this.payout = payout;
        this.penalty = penalty;
    }

    public GambleBet getBet() { return bet; }
    public GambleOutcome getOutcome() { return outcome; }
    public int getBefore() { return before; }
    public int getAfter() { return after; }
    public int getPayout() { return payout; }
    public int getPenalty() { return penalty; }
}
