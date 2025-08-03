package blockchain.txs;

import blockchain.util.CryptoUtil;

public class TransactionOutput {
    private final String id;
    private final String recipient;
    private final double value;
    private final String parentTransactionId;

    public TransactionOutput(String recipient, double value, String parentTransactionId) {
        this.recipient = recipient;
        this.value = value;
        this.parentTransactionId = parentTransactionId;
        this.id = CryptoUtil.sha256(recipient + value + parentTransactionId + System.nanoTime());
    }

    public boolean isMine(String publicKey) {
        return (publicKey.equals(this.recipient));
    }

    public String getId() { return id; }
    public String getRecipient() { return recipient; }
    public double getValue() { return value; }

    public String toJson() {
        return String.format("{\"id\":\"%s\",\"recipient\":\"%s\",\"value\":%f,\"parentTransactionId\":\"%s\"}",
                id, recipient, value, parentTransactionId);
    }
}