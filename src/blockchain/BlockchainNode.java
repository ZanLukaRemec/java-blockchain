package blockchain;

import blockchain.core.Block;
import blockchain.core.UTXOSet;
import blockchain.txs.Transaction;
import blockchain.network.Message;
import blockchain.network.MessageType;
import blockchain.network.Node;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

public class BlockchainNode {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java com.blockchain.BlockchainNode <port> [bootstrap_host:port]");
            return;
        }

        try {
            int port = Integer.parseInt(args[0]);
            boolean isBootstrap = (args.length == 1);
            Node node = new Node(port, isBootstrap);
            node.startServer();

            if (!isBootstrap) {
                String[] bootstrapAddress = args[1].split(":");
                node.connectToPeer(bootstrapAddress[0], Integer.parseInt(bootstrapAddress[1]));
            }

            runCli(node);
        } catch (Exception e) {
            System.err.println("Error starting node: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void runCli(Node node) throws java.io.IOException {
        System.out.println("Blockchain node is running. Type 'help' for a list of commands.");
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("> ");
            String line = reader.readLine();
            if (line == null) break;

            String[] command = line.split(" ");
            switch (command[0].toLowerCase()) {
                case "help": printHelp(); break;
                case "balance": printBalance(node); break;
                case "key": System.out.println("Your Public Key: " + node.getWallet().getPublicKeyString()); break;
                case "send": handleSend(command, node); break;
                case "mine": handleMine(node); break;
                case "viewchain": handleViewChain(node); break;
                case "viewblock": handleViewBlock(command, node); break;
                case "viewtx": handleViewTx(command, node); break;
                case "peers": System.out.println("Connected peers: " + node.getPeerAddresses()); break;
                case "pool": System.out.println("Pending Transactions: " + node.getTransactionPool().getPendingTransactions().size()); break;
                case "exit": System.exit(0);
                default: System.out.println("Unknown command. Type 'help' for a list of commands."); break;
            }
        }
    }

    private static void printHelp() {
        System.out.println("\n--- Blockchain Node CLI Help ---");
        System.out.println("  help                               - Shows this help message.");
        System.out.println("  key                                - Displays your wallet's public key.");
        System.out.println("  balance                            - Shows your current wallet balance.");
        System.out.println("  send <amount> <recipient_key>      - Creates and broadcasts a transaction.");
        System.out.println("  mine                               - Mines a new block with pending transactions.");
        System.out.println("  viewchain                          - Displays a simplified list of all blocks in the chain.");
        System.out.println("  viewblock <index>                  - Shows details for a specific block by its index.");
        System.out.println("  viewtx <id>                        - Shows full details for a specific transaction by its ID.");
        System.out.println("  pool                               - Shows the number of transactions in the pending pool.");
        System.out.println("  peers                              - Lists the addresses of connected peers.");
        System.out.println("  exit                               - Shuts down the node.\n");
    }

    private static void printBalance(Node node) {
        double balance = node.getWallet().getBalance(node.getBlockchain().getUtxoSet());
        System.out.println("Your current balance is: " + balance);
    }

    private static void handleSend(String[] command, Node node) {
        if (command.length < 3) {
            System.out.println("Usage: send <amount> <recipient_public_key>");
            return;
        }
        try {
            double amount = Double.parseDouble(command[1]);
            UTXOSet utxoSet = node.getBlockchain().getUtxoSet();
            Transaction tx = node.getWallet().createTransaction(
                    command[2],
                    amount,
                    utxoSet,
                    node.getTransactionPool()
            );
            if (tx != null && node.getTransactionPool().addTransaction(tx)) {
                node.broadcast(new Message(MessageType.BROADCAST_TRANSACTION, tx.toJson()));
                System.out.println("Transaction created and broadcasted. ID: " + tx.getTransactionId());
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid amount.");
        }
    }

    private static void handleMine(Node node) {
        List<Transaction> pendingTxs = node.getTransactionPool().getPendingTransactions();
        if (pendingTxs.isEmpty()) {
            System.out.println("No pending transactions to mine.");
            return;
        }
        System.out.println("Starting miner with " + pendingTxs.size() + " transactions...");
        Block newBlock = node.getBlockchain().createAndMineBlock(pendingTxs, node.getWallet().getPublicKeyString());
        if (newBlock != null) {
            node.getBlockchain().addBlock(newBlock, node.getTransactionPool());
            node.broadcast(new Message(MessageType.BROADCAST_BLOCK, newBlock.toJson()));
            System.out.println("New block mined successfully! Hash: " + newBlock.getHash());
        }
    }

    private static void handleViewChain(Node node) {
        System.out.println("--- Blockchain ---");
        List<Block> chain = node.getBlockchain().getChain();
        for (int i = 0; i < chain.size(); i++) {
            Block currentBlock = chain.get(i);
            System.out.printf("[%d] Hash: %s... (Txs: %d)\n", i, currentBlock.getHash().substring(0, 20), currentBlock.getTransactions().size());
        }
    }

    private static void handleViewBlock(String[] command, Node node) {
        if (command.length < 2) {
            System.out.println("Usage: viewblock <index>");
            return;
        }
        try {
            int index = Integer.parseInt(command[1]);
            Block block = node.getBlockchain().getChain().get(index);
            System.out.println(block.toJson());
        } catch (Exception e) {
            System.out.println("Error: Invalid block index.");
        }
    }

    private static void handleViewTx(String[] command, Node node) {
        if (command.length < 2) {
            System.out.println("Usage: viewtx <id>");
            return;
        }
        Transaction tx = node.getBlockchain().findTransactionById(command[1]);
        if (tx != null) {
            System.out.println(tx.toJson());
        } else {
            System.out.println("Transaction not found in the blockchain.");
        }
    }
}