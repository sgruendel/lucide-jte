package io.github.sgruendel.lucide.jte;

import org.junit.jupiter.api.Test;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class IconOptionsTest {
    @Test
    void defaultsAndFluentOptionsAreIndependent() {
        var custom = IconOptions.DEFAULT.size(16).fill("red").color("blue")
                .strokeWidth(3).nonScalingStroke(true).cssClass("size-4");
        assertEquals("16", custom.size());
        assertEquals("red", custom.fill());
        assertEquals("blue", custom.color());
        assertEquals("3", custom.strokeWidth());
        assertTrue(custom.nonScalingStroke());
        assertEquals("size-4", custom.attrs().get("class"));
        assertEquals("24", IconOptions.DEFAULT.size());
        assertEquals("2", IconOptions.DEFAULT.strokeWidth());
        assertFalse(IconOptions.DEFAULT.nonScalingStroke());
        assertTrue(IconOptions.DEFAULT.attrs().isEmpty());
    }

    @Test
    void numericDimensionsUsePlainDecimalsAndStringDimensionsArePreserved() {
        assertEquals(IconOptions.DEFAULT, new IconOptions(24, "none", "currentColor", 2, false, null));
        assertEquals(IconOptions.DEFAULT, IconOptions.DEFAULT.size(24.0).strokeWidth(2.0));
        var fractional = new IconOptions(16.5, "none", "currentColor", 1.5, false, null);
        assertEquals("16.5", fractional.size());
        assertEquals("1.5", fractional.strokeWidth());
        assertEquals("0.0000001", IconOptions.DEFAULT.size(1e-7).size());
        assertEquals("0", IconOptions.DEFAULT.strokeWidth(0).strokeWidth());
        var css = IconOptions.DEFAULT.size("100%").strokeWidth("1.50px").color("blue");
        assertEquals("100%", css.size());
        assertEquals("1.50px", css.strokeWidth());
    }

    @Test
    void mapsAreCopiedAndMergedWhileRetainingNullValues() {
        var input = new LinkedHashMap<String, Object>();
        input.put("title", "Original");
        input.put("hidden", false);
        input.put("unused", null);
        var options = IconOptions.DEFAULT.attrs(input);
        input.put("title", "Changed");
        assertEquals("Original", options.attrs().get("title"));
        assertTrue(options.attrs().containsKey("unused"));
        assertThrows(UnsupportedOperationException.class, () -> options.attrs().clear());
        var changed = options.attrs(Map.of("title", "Override", "aria-hidden", "true"));
        assertEquals("Override", changed.attrs().get("title"));
        assertEquals(false, changed.attrs().get("hidden"));
        assertEquals("Original", options.attrs().get("title"));
        assertNull(changed.attr("title", null).attrs().get("title"));
    }

    @Test
    void invalidDimensionsAndNullRequiredValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.size(0));
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.size(-1));
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.size(-0.0));
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.size(-0.5));
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.strokeWidth(-1));
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.strokeWidth(-0.5));
        for (double value : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.size(value));
            assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.strokeWidth(value));
        }
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.size("  "));
        assertThrows(IllegalArgumentException.class, () -> IconOptions.DEFAULT.strokeWidth(""));
        assertThrows(NullPointerException.class, () -> IconOptions.DEFAULT.size(null));
        assertThrows(NullPointerException.class, () -> IconOptions.DEFAULT.strokeWidth(null));
        assertThrows(NullPointerException.class, () -> IconOptions.DEFAULT.color(null));
        assertThrows(NullPointerException.class, () -> IconOptions.DEFAULT.fill(null));
        assertThrows(NullPointerException.class, () -> IconOptions.DEFAULT.attr(null, "value"));
    }
}
