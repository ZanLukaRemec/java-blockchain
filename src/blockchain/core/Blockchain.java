package blockchain.core;

import blockchain.txs.Transaction;
import blockchain.txs.TransactionOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Blockchain {
    private List<Block> chain = new CopyOnWriteArrayList<>();
    private final UTXOSet utxoSet;
    private final int difficulty = 4;
    private final double blockReward = 50;

    public Blockchain() {
        this.utxoSet = new UTXOSet();
    }

    public void createGenesisBlock(Wallet creatorWallet) {
        Transaction genesisTransaction = new Transaction("0", creatorWallet.getPublicKeyString(), 1000, new ArrayList<>(), null);
        TransactionOutput genesisOutput = new TransactionOutput(genesisTransaction.getRecipient(), 1000, genesisTransaction.getTransactionId());
        genesisTransaction.addOutput(genesisOutput);
        utxoSet.addGenesisUTXO(genesisOutput);

        Block genesis = new Block("0");
        genesis.addTransaction(genesisTransaction);
        genesis.mineBlock(difficulty);
        chain.add(genesis);
        System.out.println("Genesis block created with hash " + genesis.getHash());
    }

    public Block createAndMineBlock(List<Transaction> transactions, String minerAddress) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions to mine.");
            return null;
        }
        Block newBlock = new Block(getLatestBlock().getHash());

        Transaction minerReward = new Transaction("0", minerAddress, blockReward, new ArrayList<>(), null);
        minerReward.addOutput(new TransactionOutput(minerAddress, blockReward, minerReward.getTransactionId()));
        newBlock.addTransaction(minerReward);

        for (Transaction tx : transactions) {
            newBlock.addTransaction(tx);
        }

        newBlock.mineBlock(difficulty);
        return newBlock;
    }

    public synchronized boolean addBlock(Block newBlock, TransactionPool transactionPool) {
        if (!isBlockValid(newBlock)) {
            System.err.println("Received block is invalid.");
            return false;
        }
        chain.add(newBlock);
        utxoSet.update(newBlock);
        transactionPool.removeTransactions(newBlock.getTransactions());
        return true;
    }

    private boolean isBlockValid(Block block) {
        if (chain.isEmpty()) return true;
        if (!block.getPreviousHash().equals(getLatestBlock().getHash())) return false;
        String target = new String(new char[difficulty]).replace('\0', '0');
        if (!block.getHash().substring(0, difficulty).equals(target)) return false;
        return true;
    }

    public synchronized void replaceChain(List<Block> newChain, TransactionPool transactionPool) {
        if (newChain.size() <= chain.size()) {
            System.out.println("Received chain is not longer than the current chain. No change.");
            return;
        }

        System.out.println("Received a longer valid chain. Replacing current chain.");
        chain = new CopyOnWriteArrayList<>(newChain);

        utxoSet.rebuildFromChain(this);
        transactionPool.clear();
    }

    public Block getLatestBlock() {
        if (chain.isEmpty()) return null;
        return chain.get(chain.size() - 1);
    }

    public UTXOSet getUtxoSet() {
        return utxoSet;
    }

    public List<Block> getChain() { return chain; }

    public Transaction findTransactionById(String transactionId) {
        for (Block block : chain) {
            for (Transaction tx : block.getTransactions()) {
                if (tx.getTransactionId().equals(transactionId)) {
                    return tx;
                }
            }
        }
        return null;
    }

    public String toJson() {
        StringBuilder chainJson = new StringBuilder("[");
        for (int i = 0; i < chain.size(); i++) {
            chainJson.append(chain.get(i).toJson());
            if (i < chain.size() - 1) chainJson.append(",");
        }
        chainJson.append("]");
        return chainJson.toString();
    }
}