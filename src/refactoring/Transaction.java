package refactoring;

public class Transaction {
    private Account fromAcc;
    private Account toAcc;
    private double amount;
    private double fee;
    private String status;

    public Transaction(Account fromAcc, Account toAcc, double amount, double fee, String status) {
        this.fromAcc = fromAcc;
        this.toAcc = toAcc;
        this.amount = amount;
        this.fee = fee;
        this.status = status;
    }

    public Account getFromAcc() {
        return fromAcc;
    }

    public Account getToAcc() {
        return toAcc;
    }

    public double getAmount() {
        return amount;
    }

    public double getFee() {
        return fee;
    }

    public String getStatus() {
        return status;
    }
}
