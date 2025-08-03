package blockchain.txs;

public final class TransactionInput {
    private final String transactionOutputId;

    public TransactionInput(String transactionOutputId) {
        this.transactionOutputId = transactionOutputId;
    }

    public String toJson() {
        return String.format("{\"transactionOutputId\":\"%s\"}", transactionOutputId);
    }

    public String getTransactionOutputId() {
        return transactionOutputId;
    }

}