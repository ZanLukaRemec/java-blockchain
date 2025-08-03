package blockchain.network;

import blockchain.core.*;
import blockchain.util.JsonParser;

import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Node {
    private final int port;
    private final Blockchain blockchain;
    private final TransactionPool transactionPool;
    private final Wallet wallet;
    private final Map<String, PrintWriter> peers = new ConcurrentHashMap<>();

    public Node(int port, boolean isBootstrap) {
        this.port = port;
        this.blockchain = new Blockchain();
        this.transactionPool = new TransactionPool();
        this.wallet = new Wallet();

        if (isBootstrap) {
            blockchain.createGenesisBlock(this.wallet);
        }
        System.out.println("Wallet Public Key: " + wallet.getPublicKeyString());
    }

    public void startServer() {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println("Node server started on port: " + port);
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    new Thread(new PeerHandler(clientSocket, this, false)).start();
                }
            } catch (Exception e) {
                System.err.println("Server exception: " + e.getMessage());
            }
        }).start();
    }

    public void connectToPeer(String host, int port) {
        String peerAddress = host + ":" + port;
        String selfAddress = "127.0.0.1:" + this.port;

        if (peerAddress.equals(selfAddress) || peers.containsKey(peerAddress)) {
            return;
        }

        try {
            Socket socket = new Socket(host, port);
            new Thread(new PeerHandler(socket, this, true)).start();
        } catch (Exception e) {
            System.err.println("Could not connect to peer " + peerAddress);
        }
    }

    public void broadcast(Message message) {
        String json = message.toJson();
        for (PrintWriter writer : peers.values()) {
            writer.println(json);
        }
    }

    public void relay(Message message, String originPeerId) {
        String json = message.toJson();
        for (Map.Entry<String, PrintWriter> entry : peers.entrySet()) {
            if (!entry.getKey().equals(originPeerId)) {
                entry.getValue().println(json);
            }
        }
    }

    public int getPort() { return port; }
    public Blockchain getBlockchain() { return blockchain; }
    public TransactionPool getTransactionPool() { return transactionPool; }
    public Wallet getWallet() { return wallet; }
    public Map<String, PrintWriter> getPeers() { return peers; }
    public Set<String> getPeerAddresses() { return peers.keySet(); }

    public void handleChainResponse(String chainJson) {
        List<Block> newChain = JsonParser.parseChain(chainJson);
        blockchain.replaceChain(newChain, transactionPool);
    }
}