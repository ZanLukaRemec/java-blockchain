package blockchain.txs;

import blockchain.util.CryptoUtil;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class Transaction {
    private String transactionId;
    private final String sender;
    private final String recipient;
    private final double value;
    private byte[] signature;
    private final List<TransactionInput> inputs;
    private final List<TransactionOutput> outputs = new ArrayList<>();

    public Transaction(String from, String to, double value, List<TransactionInput> inputs, PrivateKey privateKey) {
        this.sender = from;
        this.recipient = to;
        this.value = value;
        this.inputs = inputs;
        this.transactionId = this.calculateHash();
        if (privateKey != null) {
            String data = from + to + value;
            this.signature = CryptoUtil.applyECDSASig(privateKey, data);
        }
    }

    public static Transaction fromJson(String sender, String recipient, double value, List<TransactionInput> inputs, String id, byte[] signature) {
        Transaction tx = new Transaction(sender, recipient, value, inputs, null);
        tx.transactionId = id;
        tx.signature = signature;
        return tx;
    }

    private String calculateHash() {
        StringBuilder inputIds = new StringBuilder();
        for (TransactionInput input : inputs) {
            inputIds.append(input.getTransactionOutputId());
        }

        return CryptoUtil.sha256(sender + recipient + value + System.nanoTime() + inputIds);
    }

    public boolean verifySignature() {
        if (inputs.isEmpty()) {
            return signature == null;
        }

        if (signature == null) {
            System.err.println("Transaction signature is missing for tx: " + transactionId);
            return false;
        }

        String data = sender + recipient + value;
        return CryptoUtil.verifyECDSASig(CryptoUtil.getPublicKeyFromString(sender), data, signature);
    }

    public void addOutput(TransactionOutput out) { this.outputs.add(out); }

    public String getTransactionId() { return transactionId;}
    public String getSender() { return sender; }
    public double getValue() { return value; }
    public List<TransactionInput> getInputs() { return inputs; }
    public List<TransactionOutput> getOutputs() { return outputs; }
    public String getRecipient(){
        return recipient;
    }

    public String toJson() {
        StringBuilder inputsJson = new StringBuilder("[");
        for (int i = 0; i < inputs.size(); i++) {
            inputsJson.append(inputs.get(i).toJson());
            if (i < inputs.size() - 1) inputsJson.append(",");
        }
        inputsJson.append("]");

        StringBuilder outputsJson = new StringBuilder("[");
        for (int i = 0; i < outputs.size(); i++) {
            outputsJson.append(outputs.get(i).toJson());
            if (i < outputs.size() - 1) outputsJson.append(",");
        }
        outputsJson.append("]");

        String signatureString = (signature != null) ? Base64.getEncoder().encodeToString(signature) : "null";

        return String.format("{\"transactionId\":\"%s\",\"sender\":\"%s\",\"recipient\":\"%s\",\"value\":%f,\"signature\":\"%s\",\"inputs\":%s,\"outputs\":%s}",
                transactionId, sender, recipient, value, signatureString, inputsJson, outputsJson);
    }
}