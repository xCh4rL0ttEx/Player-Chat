package info.xcharlottex.playerchat;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatFilterTest {

    private final ChatFilter filter = new ChatFilter(List.of("bad", "very rude"), "*", 70, 8);

    @Test
    void censorsWholeWords() {
        assertEquals("that is *** and ********* stuff", filter.censor("that is BAD and very rude stuff"));
        assertEquals("badger is fine", filter.censor("badger is fine"));
    }

    @Test
    void calmsShouting() {
        assertEquals("Hello everyone how are you", filter.calm("HELLO EVERYONE HOW ARE YOU"));
        assertEquals("OK", filter.calm("OK"));
        assertEquals("I love Minecraft", filter.calm("I love Minecraft"));
    }

    @Test
    void spotsRepeats() {
        assertTrue(ChatFilter.same("Buy my stuff!!", "buy my stuff"));
        assertFalse(ChatFilter.same("hi", "hello"));
        assertFalse(ChatFilter.same("!!!", "???"));
        assertFalse(ChatFilter.same("hi", null));
    }
}
