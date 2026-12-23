package io.github.sgruendel.lucide.jte;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import static io.github.sgruendel.lucide.jte.LucideIcons.*;
import static org.junit.jupiter.api.Assertions.*;

class IconSerializationTest {
    @Test
    void defaultIconRendersIdenticallyAfterRoundTrip() throws Exception {
        var icon = lucideInfo();
        var restored = (Icon) roundTrip(icon);
        assertEquals(icon.render(), restored.render());
        assertEquals(icon.size(16).render(), restored.size(16).render());
    }

    @Test
    void styledIconRetainsItsRendererAndAttributes() throws Exception {
        var icon = lucideCircleCheck().size("1em").fill("white").color("green")
                .strokeWidth(1.5).nonScalingStroke(true).cssClass("size-4 success")
                .attr("aria-label", "Saved & closed").attr("data-count", 3)
                .attr("hidden", false).attr("title", null);
        assertEquals(icon.render(), ((Icon) roundTrip(icon)).render());
    }

    @Test
    void missingIconFallsBackWithoutLosingTheFlashMessageOrOptions() throws Exception {
        record FlashMessage(String text, Icon icon) implements Serializable {}

        var options = IconOptions.DEFAULT.size("1em").color("blue").cssClass("notice")
                .attr("aria-label", "Information").attr("data-count", 3);
        var message = new FlashMessage("Changes saved", lucideInfo(options));
        var bytes = new ByteArrayOutputStream();
        // Simulate a session written by a version that had a different icon name.
        try (var output = new ObjectOutputStream(bytes) {
            {
                enableReplaceObject(true);
            }

            @Override
            protected Object replaceObject(Object value) {
                return "INFO".equals(value) ? "REMOVED_ICON" : value;
            }
        }) {
            output.writeObject(message);
        }

        try (var input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            var restored = (FlashMessage) input.readObject();
            assertEquals(message.text(), restored.text());
            assertEquals(lucideCircleQuestionMark(options).render(), restored.icon().render());
        }
    }

    @Test
    void standaloneOptionsRetainTheirValues() throws Exception {
        var options = IconOptions.DEFAULT.size(16).strokeWidth("var(--stroke)").cssClass("small")
                .attr("data-count", 3).attr("hidden", false).attr("title", null);
        assertEquals(IconOptions.DEFAULT, roundTrip(IconOptions.DEFAULT));
        assertEquals(options, roundTrip(options));
    }

    @Test
    void nonSerializableAttributesFailOnWrite() {
        var options = IconOptions.DEFAULT.attr("data-value", new Object());
        assertThrows(NotSerializableException.class, () -> serialize(options));
        assertThrows(NotSerializableException.class, () -> serialize(lucideInfo(options)));
    }

    private static Object roundTrip(Object value) throws IOException, ClassNotFoundException {
        try (var input = new ObjectInputStream(new ByteArrayInputStream(serialize(value)))) {
            return input.readObject();
        }
    }

    private static byte[] serialize(Object value) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var output = new ObjectOutputStream(bytes)) {
            output.writeObject(value);
        }
        return bytes.toByteArray();
    }
}
