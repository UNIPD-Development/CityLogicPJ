package ui;

public class InsufficientBudgetException extends RuntimeException {

    private final int budget;
    private final int cost;

    public InsufficientBudgetException(int budget, int cost) {
        super("Insufficient budget: have " + budget + ", need " + cost);
        this.budget = budget;
        this.cost   = cost;
    }

    public int getBudget() { return budget; }
    public int getCost()   { return cost; }
}
