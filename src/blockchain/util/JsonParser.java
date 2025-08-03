package blockchain.util;

import blockchain.core.*;
import blockchain.txs.*;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class JsonParser {

    public static String getJsonValue(String json, String key) {
        String keyPattern = "\"" + key + "\":";
        int keyIndex = json.indexOf(keyPattern);
        if (keyIndex == -1) return null;
        int valueStartIndex = keyIndex + keyPattern.length();
        char firstChar = json.charAt(valueStartIndex);

        if (firstChar == '\"') {
            int valueEndIndex = json.indexOf('\"', valueStartIndex + 1);
            return json.substring(valueStartIndex + 1, valueEndIndex);
        } else if (firstChar == '[') {
            int balance = 1;
            int valueEndIndex = valueStartIndex + 1;
            while (valueEndIndex < json.length() && balance > 0) {
                if (json.charAt(valueEndIndex) == '[') balance++;
                if (json.charAt(valueEndIndex) == ']') balance--;
                valueEndIndex++;
            }
            return json.substring(valueStartIndex, valueEndIndex);
        } else {
            int valueEndIndex = json.length();
            int commaIndex = json.indexOf(',', valueStartIndex);
            int braceIndex = json.indexOf('}', valueStartIndex);
            if (commaIndex != -1) valueEndIndex = Math.min(valueEndIndex, commaIndex);
            if (braceIndex != -1) valueEndIndex = Math.min(valueEndIndex, braceIndex);
            return json.substring(valueStartIndex, valueEndIndex).trim();
        }
    }

    public static List<String> getJsonObjectsFromArray(String jsonArray) {
        List<String> objects = new ArrayList<>();
        if (jsonArray == null || !jsonArray.startsWith("[") || jsonArray.length() <= 2) return objects;
        String content = jsonArray.substring(1, jsonArray.length() - 1);
        int balance = 0;
        int start = 0;
        for (int i = 0; i < content.length(); i++) {
            if (content.charAt(i) == '{') balance++;
            else if (content.charAt(i) == '}') balance--;
            if (balance == 0 && content.charAt(i) == '}') {
                objects.add(content.substring(start, i + 1));
                if (i + 1 < content.length() && content.charAt(i + 1) == ',') {
                    start = i + 2;
                }
            }
        }
        return objects;
    }

    public static Transaction parseTransaction(String json) {
        String id = getJsonValue(json, "transactionId");
        String sender = getJsonValue(json, "sender");
        String recipient = getJsonValue(json, "recipient");
        double value = Double.parseDouble(getJsonValue(json, "value"));
        String sigStr = getJsonValue(json, "signature");
        byte[] signature = !"null".equals(sigStr) ? Base64.getDecoder().decode(sigStr) : null;

        List<TransactionInput> inputs = new ArrayList<>();
        String inputsJsonArray = getJsonValue(json, "inputs");
        for (String inputJson : getJsonObjectsFromArray(inputsJsonArray)) {
            inputs.add(new TransactionInput(getJsonValue(inputJson, "transactionOutputId")));
        }

        Transaction tx = Transaction.fromJson(sender, recipient, value, inputs, id, signature);

        String outputsJsonArray = getJsonValue(json, "outputs");
        for (String outputJson : getJsonObjectsFromArray(outputsJsonArray)) {
            tx.addOutput(new TransactionOutput(getJsonValue(outputJson, "recipient"), Double.parseDouble(getJsonValue(outputJson, "value")), getJsonValue(outputJson, "parentTransactionId")));
        }
        return tx;
    }

    public static Block parseBlock(String json) {
        Block block = new Block(getJsonValue(json, "previousHash"));
        block.setHash(getJsonValue(json, "hash"));
        block.setTimeStamp(Long.parseLong(getJsonValue(json, "timeStamp")));
        block.setNonce(Integer.parseInt(getJsonValue(json, "nonce")));
        String txsJsonArray = getJsonValue(json, "transactions");
        for (String txJson : getJsonObjectsFromArray(txsJsonArray)) {
            block.addTransaction(parseTransaction(txJson));
        }
        return block;
    }

    public static List<Block> parseChain(String json) {
        List<Block> chain = new ArrayList<>();
        for (String blockJson : getJsonObjectsFromArray(json)) {
            chain.add(parseBlock(blockJson));
        }
        return chain;
    }

    public static List<String> parsePeerList(String json) {
        List<String> peers = new ArrayList<>();
        if (json == null || !json.startsWith("[") || json.length() <= 2) return peers;

        String content = json.substring(1, json.length() - 1);

        if (content.isEmpty()) return peers;

        for (String peerStr : content.split(",")) {
            peers.add(peerStr.replace("\"", "").trim());
        }
        return peers;
    }
}