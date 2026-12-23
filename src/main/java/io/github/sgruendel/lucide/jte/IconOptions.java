package io.github.sgruendel.lucide.jte;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable SVG options shared by every Lucide icon. Attribute maps are copied;
 * values retain their normal JTE attribute semantics (strings, booleans, or null).
 * Java serialization requires serializable custom attribute values.
 *
 * @param size non-blank SVG width and height, such as {@code "24"} or {@code "1em"}
 * @param fill SVG fill, normally {@code "none"}
 * @param color SVG stroke color, normally {@code "currentColor"}
 * @param strokeWidth non-blank SVG stroke width, such as {@code "1.5"} or {@code "2px"}
 * @param nonScalingStroke whether to keep the on-screen stroke width constant when resizing,
 *        using {@code vector-effect="non-scaling-stroke"}
 * @param attrs extra HTML attributes; null means no extra attributes. Rendering rejects names
 *        the icon already sets, such as {@code width} or {@code stroke-width}
 */
public record IconOptions(String size, String fill, String color, String strokeWidth,
                          boolean nonScalingStroke, Map<String, ?> attrs) implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Default Lucide options: 24 pixels, no fill, currentColor, stroke width 2. */
    public static final IconOptions DEFAULT = new IconOptions("24", "none", "currentColor", "2", false, Map.of());

    /** Creates options with non-blank SVG values for size and stroke width. */
    public IconOptions {
        if (Objects.requireNonNull(size, "size").isBlank()) {
            throw new IllegalArgumentException("Icon size must not be blank");
        }
        if (Objects.requireNonNull(strokeWidth, "strokeWidth").isBlank()) {
            throw new IllegalArgumentException("Stroke width must not be blank");
        }
        Objects.requireNonNull(fill, "fill");
        Objects.requireNonNull(color, "color");
        if (attrs == null) {
            attrs = Map.of();
        } else {
            var copy = new LinkedHashMap<String, Object>();
            attrs.forEach((key, value) -> copy.put(Objects.requireNonNull(key, "attribute name"), value));
            attrs = Collections.unmodifiableMap(copy);
        }
    }

    /** Creates options with a positive size and a nonnegative stroke width. */
    public IconOptions(int size, String fill, String color, int strokeWidth,
                       boolean nonScalingStroke, Map<String, ?> attrs) {
        this((double) size, fill, color, strokeWidth, nonScalingStroke, attrs);
    }

    /** Creates options with finite numeric dimensions, allowing fractional values. */
    public IconOptions(double size, String fill, String color, double strokeWidth,
                       boolean nonScalingStroke, Map<String, ?> attrs) {
        this(formatSize(size), fill, color, formatStrokeWidth(strokeWidth), nonScalingStroke, attrs);
    }

    private static String formatSize(double size) {
        if (!Double.isFinite(size) || size <= 0) {
            throw new IllegalArgumentException("Icon size must be finite and positive");
        }
        return number(size);
    }

    private static String formatStrokeWidth(double strokeWidth) {
        if (!Double.isFinite(strokeWidth) || strokeWidth < 0) {
            throw new IllegalArgumentException("Stroke width must be finite and nonnegative");
        }
        return number(strokeWidth);
    }

    private static String number(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    /** Returns options with a positive width and height in pixels. */
    public IconOptions size(int size) {
        return size((double) size);
    }

    /** Returns options with a finite, positive width and height in pixels. */
    public IconOptions size(double size) {
        return size(formatSize(size));
    }

    /** Returns options with a non-blank SVG size such as {@code "1em"} for both width and height. */
    public IconOptions size(String size) {
        return new IconOptions(size, fill, color, strokeWidth, nonScalingStroke, attrs);
    }

    /** Returns options with the given fill. */
    public IconOptions fill(String fill) {
        return new IconOptions(size, fill, color, strokeWidth, nonScalingStroke, attrs);
    }

    /** Returns options with the given stroke color. */
    public IconOptions color(String color) {
        return new IconOptions(size, fill, color, strokeWidth, nonScalingStroke, attrs);
    }

    /** Returns options with a nonnegative stroke width. */
    public IconOptions strokeWidth(int strokeWidth) {
        return strokeWidth((double) strokeWidth);
    }

    /** Returns options with a finite, nonnegative stroke width. */
    public IconOptions strokeWidth(double strokeWidth) {
        return strokeWidth(formatStrokeWidth(strokeWidth));
    }

    /** Returns options with a non-blank SVG stroke width such as {@code "var(--icon-stroke)"}. */
    public IconOptions strokeWidth(String strokeWidth) {
        return new IconOptions(size, fill, color, strokeWidth, nonScalingStroke, attrs);
    }

    /** Returns options that keep the on-screen stroke width constant when resizing. */
    public IconOptions nonScalingStroke(boolean nonScalingStroke) {
        return new IconOptions(size, fill, color, strokeWidth, nonScalingStroke, attrs);
    }

    /** Merges attributes; additions replace existing values with the same name. */
    public IconOptions attrs(Map<String, ?> additions) {
        var merged = new LinkedHashMap<String, Object>(attrs);
        merged.putAll(Objects.requireNonNull(additions, "additions"));
        return new IconOptions(size, fill, color, strokeWidth, nonScalingStroke, merged);
    }

    /** Sets an attribute; false or null omit it when rendered. */
    public IconOptions attr(String name, Object value) {
        var merged = new LinkedHashMap<String, Object>(attrs);
        merged.put(Objects.requireNonNull(name, "name"), value);
        return new IconOptions(size, fill, color, strokeWidth, nonScalingStroke, merged);
    }

    /** Sets additional CSS classes, appended to the icon's built-in Lucide classes. */
    public IconOptions cssClass(String classes) {
        return attr("class", classes);
    }
}
