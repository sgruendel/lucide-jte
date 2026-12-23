package io.github.sgruendel.lucide.jte;

import gg.jte.TemplateOutput;
import gg.jte.models.runtime.JteModel;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable, renderable Lucide icon. Fluent methods return new icons and preserve
 * the original icon's options. Obtain icons from {@link LucideIcons}.
 * Java serialization requires serializable custom attribute values.
 * If the icon name is unavailable when deserializing, the icon falls back to
 * {@link LucideIcons#lucideCircleQuestionMark(IconOptions)} with the stored options.
 */
public final class Icon implements JteModel, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final IconRenderer renderer;
    private final IconOptions options;

    Icon(IconRenderer renderer, IconOptions options) {
        this.renderer = Objects.requireNonNull(renderer, "renderer");
        this.options = Objects.requireNonNull(options, "options");
    }

    // Store the name as a string so a removed enum constant cannot abort the session read.
    @Serial
    private Object writeReplace() {
        return new SerializedIcon(renderer.name(), options);
    }

    @Serial
    private void readObject(ObjectInputStream input) throws InvalidObjectException {
        throw new InvalidObjectException("Serialization proxy required");
    }

    private record SerializedIcon(String name, IconOptions options) implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Serial
        private Object readResolve() throws InvalidObjectException {
            if (name == null || options == null) {
                throw new InvalidObjectException("Missing icon name or options");
            }
            IconRenderer renderer;
            try {
                renderer = IconRenderer.valueOf(name);
            } catch (IllegalArgumentException unknownName) {
                renderer = IconRenderer.CIRCLE_QUESTION_MARK;
            }
            return new Icon(renderer, options);
        }
    }

    /** Returns an icon with a positive width and height in pixels. */
    public Icon size(int size) {
        return new Icon(renderer, options.size(size));
    }

    /** Returns an icon with a finite, positive width and height in pixels. */
    public Icon size(double size) {
        return new Icon(renderer, options.size(size));
    }

    /** Returns an icon with a non-blank SVG size such as {@code "1em"} for both width and height. */
    public Icon size(String size) {
        return new Icon(renderer, options.size(size));
    }

    /** Returns an icon with the given fill. */
    public Icon fill(String fill) {
        return new Icon(renderer, options.fill(fill));
    }

    /** Returns an icon with the given stroke color. */
    public Icon color(String color) {
        return new Icon(renderer, options.color(color));
    }

    /** Returns an icon with a nonnegative stroke width. */
    public Icon strokeWidth(int strokeWidth) {
        return new Icon(renderer, options.strokeWidth(strokeWidth));
    }

    /** Returns an icon with a finite, nonnegative stroke width. */
    public Icon strokeWidth(double strokeWidth) {
        return new Icon(renderer, options.strokeWidth(strokeWidth));
    }

    /** Returns an icon with a non-blank SVG stroke width such as {@code "var(--icon-stroke)"}. */
    public Icon strokeWidth(String strokeWidth) {
        return new Icon(renderer, options.strokeWidth(strokeWidth));
    }

    /** Returns an icon that keeps the on-screen stroke width constant when resizing. */
    public Icon nonScalingStroke(boolean nonScalingStroke) {
        return new Icon(renderer, options.nonScalingStroke(nonScalingStroke));
    }

    /** Merges attributes; additions replace existing values with the same name. */
    public Icon attrs(Map<String, ?> additions) {
        return new Icon(renderer, options.attrs(additions));
    }

    /** Sets an attribute; false or null omit it when rendered. */
    public Icon attr(String name, Object value) {
        return new Icon(renderer, options.attr(name, value));
    }

    /** Sets additional CSS classes, appended to the built-in Lucide classes. */
    public Icon cssClass(String classes) {
        return new Icon(renderer, options.cssClass(classes));
    }

    @Override
    public void render(TemplateOutput output) {
        renderer.render(options).render(output);
    }

    @Override
    public void writeTo(TemplateOutput output) {
        render(output);
    }
}
