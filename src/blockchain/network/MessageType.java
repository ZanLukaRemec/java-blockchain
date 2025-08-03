package blockchain.network;

public enum MessageType {
    HANDSHAKE,
    QUERY_PEERS,
    RESPONSE_PEERS,
    QUERY_ALL,
    RESPONSE_BLOCKCHAIN,
    BROADCAST_TRANSACTION,
    BROADCAST_BLOCK
}