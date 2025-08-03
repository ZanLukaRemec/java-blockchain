package blockchain.core;

import blockchain.txs.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UTXOSet {
    private final Map<String, TransactionOutput> utxos = new ConcurrentHashMap<>();
    public synchronized void rebuildFromChain(Blockchain blockchain) {
        this.clear();
        for (Block block : blockchain.getChain()) {
            this.update(block);
        }
        System.out.println("UTXO set rebuild complete. Total UTXOs: " + utxos.size());
    }

    public synchronized void update(Block block) {
        for (Transaction tx : block.getTransactions()) {
            // Remove the UTXOs that are now spent (inputs)
            for (TransactionInput input : tx.getInputs()) {
                utxos.remove(input.getTransactionOutputId());
            }
            // Add the new UTXOs created in this block (outputs)
            for (TransactionOutput output : tx.getOutputs()) {
                utxos.put(output.getId(), output);
            }
        }
    }
    public void addGenesisUTXO(TransactionOutput utxo) {
        utxos.put(utxo.getId(), utxo);
    }

    public void clear() {
        utxos.clear();
    }

    public Map<String, TransactionOutput> getAll() {
        return utxos;
    }
}