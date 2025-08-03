package blockchain.network;

import blockchain.core.Block;
import blockchain.txs.Transaction;
import blockchain.util.JsonParser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class PeerHandler implements Runnable {
    private final Socket socket;
    private final Node node;
    private final boolean isInitiator;
    private PrintWriter out;
    private String peerId = null;

    public PeerHandler(Socket socket, Node node, boolean isInitiator) {
        this.socket = socket;
        this.node = node;
        this.isInitiator = isInitiator;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            this.out = new PrintWriter(socket.getOutputStream(), true);

            if (isInitiator) {
                String handshakeMsg = String.format("{\"port\":%d}", node.getPort());
                sendMessage(new Message(MessageType.HANDSHAKE, handshakeMsg));
            }

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                Message message = Message.fromJson(inputLine);
                if (message == null) continue;
                if (this.peerId == null && message.type != MessageType.HANDSHAKE) continue;

                System.out.println("Received from " + (peerId != null ? peerId : "new peer") + ": " + message.type);

                switch (message.type) {
                    case HANDSHAKE: handleHandshake(message); break;
                    case QUERY_PEERS: handleQueryPeers(); break;
                    case RESPONSE_PEERS: handleResponsePeers(message); break;
                    case QUERY_ALL: sendMessage(new Message(MessageType.RESPONSE_BLOCKCHAIN, node.getBlockchain().toJson())); break;
                    case RESPONSE_BLOCKCHAIN: node.handleChainResponse(message.data); break;
                    case BROADCAST_TRANSACTION: handleBroadcastTransaction(message); break;
                    case BROADCAST_BLOCK: handleBroadcastBlock(message); break;
                }
            }
        } catch (Exception e) {
            System.err.println("An error occurred in PeerHandler for " + (peerId != null ? peerId : "a new peer"));
            e.printStackTrace();
        } finally {
            if (peerId != null) {
                node.getPeers().remove(peerId);
                System.out.println("Peer disconnected: " + peerId);
            }
        }
    }

    private void handleHandshake(Message message) {
        String remotePortStr = JsonParser.getJsonValue(message.data, "port");
        this.peerId = socket.getInetAddress().getHostAddress() + ":" + remotePortStr;
        node.getPeers().put(this.peerId, this.out);
        System.out.println("Handshake complete. Peer identified as: " + this.peerId);

        if (!isInitiator) {
            String handshakeMsg = String.format("{\"port\":%d}", node.getPort());
            sendMessage(new Message(MessageType.HANDSHAKE, handshakeMsg));
        }

        sendMessage(new Message(MessageType.QUERY_ALL, "null"));
        sendMessage(new Message(MessageType.QUERY_PEERS, "null"));
    }

    private void handleQueryPeers() {
        StringBuilder peersJson = new StringBuilder("[");
        for (String addr : node.getPeerAddresses()) {
            if (!addr.equals(this.peerId)) {
                peersJson.append("\"").append(addr).append("\",");
            }
        }
        if (peersJson.length() > 1) peersJson.deleteCharAt(peersJson.length() - 1);
        peersJson.append("]");
        sendMessage(new Message(MessageType.RESPONSE_PEERS, peersJson.toString()));
    }

    private void handleResponsePeers(Message message) {
        List<String> peerList = JsonParser.parsePeerList(message.data);
        for (String peerAddr : peerList) {
            String[] parts = peerAddr.split(":");
            node.connectToPeer(parts[0], Integer.parseInt(parts[1]));
        }
    }

    private void handleBroadcastTransaction(Message message) {
        Transaction tx = JsonParser.parseTransaction(message.data);
        if (node.getTransactionPool().addTransaction(tx)) {
            node.relay(message, this.peerId);
        }
    }

    private void handleBroadcastBlock(Message message) {
        Block block = JsonParser.parseBlock(message.data);
        if (node.getBlockchain().addBlock(block, node.getTransactionPool())) {
            System.out.println("Relaying valid new block " + block.getHash().substring(0, 10) + "... to other peers.");
            node.relay(message, this.peerId);
        }
    }

    private void sendMessage(Message message) {
        if (out != null) {
            out.println(message.toJson());
        }
    }
}