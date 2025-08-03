package blockchain.core;

import blockchain.util.CryptoUtil;
import blockchain.txs.Transaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class Block {
    private String hash;
    private final String previousHash;
    private String merkleRoot;
    private final List<Transaction> transactions = new ArrayList<>();
    private long timeStamp;
    private int nonce;

    public Block(String previousHash) {
        this.previousHash = previousHash;
        this.timeStamp = new Date().getTime();
        this.hash = calculateHash();
    }

    public String calculateHash() {
        return CryptoUtil.sha256(previousHash + timeStamp + nonce + merkleRoot);
    }

    public void mineBlock(int difficulty) {
        this.merkleRoot = CryptoUtil.simpleRoot(transactions);
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }
    }

    public void addTransaction(Transaction transaction) {
        if (transaction != null) {
            transactions.add(transaction);
        }
    }

    public String getHash() { return hash; }
    public String getPreviousHash() { return previousHash; }
    public List<Transaction> getTransactions() { return transactions; }

    public void setHash(String hash) { this.hash = hash; }
    public void setTimeStamp(long timeStamp) { this.timeStamp = timeStamp; }
    public void setNonce(int nonce) { this.nonce = nonce; }

    public String toJson() {
        StringBuilder txsJson = new StringBuilder("[");
        for (int i = 0; i < transactions.size(); i++) {
            txsJson.append(transactions.get(i).toJson());
            if (i < transactions.size() - 1) txsJson.append(",");
        }
        txsJson.append("]");

        return String.format("{\"hash\":\"%s\",\"previousHash\":\"%s\",\"merkleRoot\":\"%s\",\"timeStamp\":%d,\"nonce\":%d,\"transactions\":%s}",
                hash, previousHash, merkleRoot, timeStamp, nonce, txsJson);
    }
}