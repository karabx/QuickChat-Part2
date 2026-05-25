package quickchat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class Message {

    private String messageID;
    private String recipient;
    private String messageText;
    private String messageHash;
    private String status;

    private static ArrayList<Message> messageList = new ArrayList<>();
    private static int totalMessagesSent = 0;

    public Message(String recipient, String messageText) {
        this.messageID = generateMessageID();
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageHash = createMessageHash();
        this.status = "";
    }

    public String getMessageID()   { return messageID;   }
    public String getRecipient()   { return recipient;   }
    public String getMessageText() { return messageText; }
    public String getMessageHash() { return messageHash; }
    public String getStatus()      { return status;      }

    public boolean checkMessageID() {
        return messageID.length() <= 10;
    }

    public String checkRecipientCell() {
    if (recipient.startsWith("+")) {
        return "Cell phone number successfully captured.";
    } else {
        return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
    }
}

    public String createMessageHash() {
        String firstTwo = messageID.substring(0, 2);
        int msgNumber = messageList.size();
        String[] words = messageText.trim().split("\\s+");
        String firstWord = words[0];
        String lastWord = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");
        return (firstTwo + ":" + msgNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    public String SentMessage(int choice) {
        switch (choice) {
            case 1:
                status = "Sent";
                messageList.add(this);
                totalMessagesSent++;
                return "Message successfully sent.";
            case 2:
                status = "Disregarded";
                return "Press 0 to delete the message.";
            case 3:
                status = "Stored";
                messageList.add(this);
                storeMessage();
                return "Message successfully stored.";
            default:
                return "Invalid option selected.";
        }
    }

    public static String printMessages() {
        if (messageList.isEmpty()) {
            return "No messages sent yet.";
        }
        StringBuilder sb = new StringBuilder();
        for (Message m : messageList) {
            if (m.getStatus().equals("Sent")) {
                sb.append("Message ID   : ").append(m.getMessageID()).append("\n");
                sb.append("Message Hash : ").append(m.getMessageHash()).append("\n");
                sb.append("Recipient    : ").append(m.getRecipient()).append("\n");
                sb.append("Message      : ").append(m.getMessageText()).append("\n");
                sb.append("------------------------------------------\n");
            }
        }
        return sb.toString();
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    public void storeMessage() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Message m : messageList) {
                JSONObject obj = new JSONObject();
                obj.put("messageID", m.getMessageID());
                obj.put("messageHash", m.getMessageHash());
                obj.put("recipient", m.getRecipient());
                obj.put("message", m.getMessageText());
                obj.put("status", m.getStatus());
                jsonArray.put(obj);
            }
            FileWriter file = new FileWriter("messages.json");
            file.write(jsonArray.toString(4));
            file.flush();
            file.close();
        } catch (IOException e) {
            System.out.println("Error saving messages: " + e.getMessage());
        }
    }

    public static String validateMessageLength(String text) {
        if (text.length() <= 250) {
            return "Message ready to send.";
        } else {
            int excess = text.length() - 250;
            return "Message exceeds 250 characters by " + excess + "; please reduce the size.";
        }
    }

    private static String generateMessageID() {
        Random rand = new Random();
        long id = (long)(rand.nextDouble() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(id);
    }

    public static void resetState() {
        messageList.clear();
        totalMessagesSent = 0;
    }
}
