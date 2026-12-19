package hospital.model.Queue;

public enum QueuePriority {
    NORMAL(1),
    HIGH(2),
    URGENT(3);

    private final int rank;

    QueuePriority(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }
}