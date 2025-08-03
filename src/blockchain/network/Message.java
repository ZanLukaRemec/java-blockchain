package blockchain.network;

import blockchain.util.JsonParser;

public class Message {
    public final MessageType type;
    public final String data;

    public Message(MessageType type, String data) {
        this.type = type;
        this.data = data;
    }

    public String toJson() {
        return String.format("{\"type\":\"%s\",\"data\":%s}", type.name(), data);
    }

    public static Message fromJson(String json) {
        try {
            String typeStr = JsonParser.getJsonValue(json, "type");
            String dataKey = "\"data\":";
            int dataIndex = json.indexOf(dataKey);
            String dataStr = json.substring(dataIndex + dataKey.length(), json.length() - 1);

            return new Message(MessageType.valueOf(typeStr), dataStr);
        } catch (Exception e) {
            System.err.println("Could not parse message JSON: " + json);
            e.printStackTrace();
            return null;
        }
    }
}