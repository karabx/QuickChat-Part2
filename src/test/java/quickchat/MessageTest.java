package quickchat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MessageTest {

    @BeforeEach
    void setUp() {
        Message.resetState();
    }

    @Test
    void testMessageLengthSuccess() {
        String message = "Hi Mike, can you join us for dinner tonight?";
        String result = Message.validateMessageLength(message);
        assertEquals("Message ready to send.", result);
    }

    @Test
    void testMessageLengthFailure() {
        String message = "a".repeat(260);
        String result = Message.validateMessageLength(message);
        assertTrue(result.contains("Message exceeds 250 characters by"));
    }

    @Test
    void testCheckRecipientCellSuccess() {
        Message msg = new Message("+2771869300", "Hello there");
        String result = msg.checkRecipientCell();
        assertEquals("Cell phone number successfully captured.", result);
    }

    @Test
    void testCheckRecipientCellFailure() {
        Message msg = new Message("08575975889", "Hi Keegan, did you receive the payment?");
        String result = msg.checkRecipientCell();
        assertEquals("Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.", result);
    }

    @Test
    void testMessageHashCorrect() {
        Message msg = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        String hash = msg.getMessageHash();
        assertTrue(hash.endsWith(":HITONIGHT"), "Hash should end with :HITONIGHT but was: " + hash);
        assertEquals(hash, hash.toUpperCase());
    }

    @Test
    void testMessageHashLoop() {
        String[] messages = {
            "Hi Mike, can you join us for dinner tonight?",
            "Hi Keegan, did you receive the payment?"
        };
        String[] recipients = {"+27718693002", "+2785759588"};

        for (int i = 0; i < messages.length; i++) {
            Message msg = new Message(recipients[i], messages[i]);
            String hash = msg.getMessageHash();
            assertNotNull(hash);
            assertFalse(hash.isEmpty());
            assertEquals(hash, hash.toUpperCase());
        }
    }

    @Test
    void testMessageIDCreated() {
        Message msg = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        String id = msg.getMessageID();
        assertNotNull(id);
        assertFalse(id.isEmpty());
        assertTrue(msg.checkMessageID());
        System.out.println("Message ID generated: " + id);
        assertTrue(id.length() == 10, "Message ID should be exactly 10 digits");
    }

    @Test
    void testSentMessageSend() {
        Message msg = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        String result = msg.SentMessage(1);
        assertEquals("Message successfully sent.", result);
    }

    @Test
    void testSentMessageDisregard() {
        Message msg = new Message("+2785759588", "Hi Keegan, did you receive the payment?");
        String result = msg.SentMessage(2);
        assertEquals("Press 0 to delete the message.", result);
    }

    @Test
    void testSentMessageStore() {
        Message msg = new Message("+27718693002", "Test store message");
        String result = msg.SentMessage(3);
        assertEquals("Message successfully stored.", result);
    }

    @Test
    void testReturnTotalMessages() {
        Message msg1 = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        msg1.SentMessage(1);

        Message msg2 = new Message("+2785759588", "Hi Keegan, did you receive the payment?");
        msg2.SentMessage(2);

        assertEquals(1, Message.returnTotalMessages());
    }
}
