package blockchain.core;

import blockchain.txs.*;

import blockchain.util.CryptoUtil;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Wallet {
    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    public Wallet() {
        KeyPair keyPair = CryptoUtil.generateKeyPair();
        privateKey = keyPair.getPrivate();
        publicKey = keyPair.getPublic();
    }

    public double getBalance(UTXOSet utxoSet) {
        double total = 0;
        for (TransactionOutput utxo : utxoSet.getAll().values()) {
            if (utxo.isMine(getPublicKeyString())) {
                total += utxo.getValue();
            }
        }
        return total;
    }

    public Transaction createTransaction(String recipientKey, double value, UTXOSet utxoSet, TransactionPool transactionPool) {
        // Remove all the UTXOs from the pending transactions.
        Map<String, TransactionOutput> spendableUTXOs = new HashMap<>(utxoSet.getAll());
        for (Transaction pendingTx : transactionPool.getPendingTransactions()) {
            for (TransactionInput input : pendingTx.getInputs()) {
                spendableUTXOs.remove(input.getTransactionOutputId());
            }
        }

        // Add UTXOs needed as inputs to fulfill the value
        double totalInputValue = 0;
        ArrayList<TransactionInput> inputs = new ArrayList<>();
        for (TransactionOutput utxo : spendableUTXOs.values()) {
            if (utxo.isMine(getPublicKeyString())) {
                totalInputValue += utxo.getValue();
                inputs.add(new TransactionInput(utxo.getId()));
                if (totalInputValue >= value) break;
            }
        }

        // If not enough balance discard the transaction.
        if (totalInputValue < value) {
            System.out.println("Not enough available funds (considering pending transactions). Transaction discarded.");
            return null;
        }

        // Create the transaction and add the outputs.
        Transaction newTransaction = new Transaction(getPublicKeyString(), recipientKey, value, inputs, this.privateKey);
        newTransaction.addOutput(new TransactionOutput(recipientKey, value, newTransaction.getTransactionId()));
        double change = totalInputValue - value;
        if (change > 0) {
            newTransaction.addOutput(new TransactionOutput(getPublicKeyString(), change, newTransaction.getTransactionId()));
        }

        return newTransaction;
    }

    public String getPublicKeyString() { return CryptoUtil.getKeyString(publicKey); }
}