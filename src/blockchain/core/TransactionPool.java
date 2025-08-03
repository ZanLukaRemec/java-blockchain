package blockchain.core;

import blockchain.txs.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TransactionPool {
    private final Map<String, Transaction> pendingTransactions = new ConcurrentHashMap<>();

    public synchronized boolean addTransaction(Transaction tx) {
        if (tx == null || pendingTransactions.containsKey(tx.getTransactionId())) {
            return false;
        }

        if (!tx.verifySignature()) {
            System.err.println("Transaction signature failed to verify for tx: " + tx.getTransactionId());
            return false;
        }

        // For each pending transaction check if its inputs are equal to the inputs of the new transaction. If yes, we are double spending
        // if not, it is a valid transaction.
        for (Transaction pendingTx : pendingTransactions.values()) {
            for (TransactionInput pendingInput : pendingTx.getInputs()) {
                for (TransactionInput newInput : tx.getInputs()) {
                    if (pendingInput.getTransactionOutputId().equals(newInput.getTransactionOutputId())) {
                        System.err.println("Input " + newInput.getTransactionOutputId() + " is already spent in another pending transaction.");
                        return false;
                    }
                }
            }
        }

        pendingTransactions.put(tx.getTransactionId(), tx);
        return true;
    }

    public void removeTransactions(List<Transaction> txs) {
        for (Transaction tx : txs) {
            pendingTransactions.remove(tx.getTransactionId());
        }
    }

    public List<Transaction> getPendingTransactions() {
        return new ArrayList<>(pendingTransactions.values());
    }

    public void clear() {
        pendingTransactions.clear();
    }
}