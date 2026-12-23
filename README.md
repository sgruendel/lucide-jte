# Lucide for JTE

[![Maven Central][maven-badge]][maven-central]
[![Build status][build-badge]][build-status]
[![Java 17+][java-badge]](#dependency)
[![Lucide 1.96.0][lucide-badge]](https://lucide.dev/)
[![License: MIT][license-badge]](LICENSE)

[maven-badge]: https://img.shields.io/maven-central/v/io.github.sgruendel/lucide-jte.svg
[maven-central]: https://central.sonatype.com/artifact/io.github.sgruendel/lucide-jte
[build-badge]: https://github.com/sgruendel/lucide-jte/actions/workflows/verify.yaml/badge.svg?branch=main
[build-status]: https://github.com/sgruendel/lucide-jte/actions/workflows/verify.yaml
[java-badge]: https://img.shields.io/badge/Java-17%2B-blue.svg
[lucide-badge]: https://img.shields.io/badge/Lucide-1.96.0-f56565.svg
[license-badge]: https://img.shields.io/badge/License-MIT-green.svg

Type-safe [Lucide](https://lucide.dev/) icon components for
[Java Template Engine (JTE)](https://jte.gg/). A regular Java library with no
Spring or Basecoat dependency.

Requires Java 17 or newer. Built with JTE 3.2.5 and Lucide 1.96.0.

## Dependency

Available on [Maven Central][maven-central]. Add the dependency to your project:

```xml
<dependency>
    <groupId>io.github.sgruendel</groupId>
    <artifactId>lucide-jte</artifactId>
    <version>1.96.0</version>
</dependency>
```

For Gradle (Kotlin DSL):

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.sgruendel:lucide-jte:1.96.0")
}
```

## Use icons in a JTE template

```jte
@import static io.github.sgruendel.lucide.jte.LucideIcons.*

${lucideMailSearch()}
${lucideBookOpen()}

<button>
  ${lucideCheck().size(16).cssClass("size-4")}
  Save
</button>

${lucideBookOpen().attr("aria-label", "Documentation").attr("role", "img")}
```

Each helper returns an immutable `Icon` with Lucide's default options. Chain styling
methods directly on the icon; each call returns a new icon. JTE renders the SVG
when the icon is inserted with `${...}`.
The consumer's ordinary JTE template resolver works in both development and
precompiled production builds. No template extraction or custom resolver is needed.
Consumers do not need Node or npm.

Icon factory methods use a `lucide` prefix followed by the camel case icon name:
`book-open` becomes `lucideBookOpen`, `package` becomes `lucidePackage`, and
`import` becomes `lucideImport`. Lucide alias exports do not create duplicate methods.
The same naming applies to the generated static and dynamic APIs.

Starting with 1.55.0, the unprefixed methods have been removed. Update calls such as
`check()` to `lucideCheck()` and `packageIcon()` to `lucidePackage()`. Fluent styling
methods such as `size()` and `color()` are unchanged.

## Use icons from Java

```java
import static io.github.sgruendel.lucide.jte.LucideIcons.*;

String svg = lucideCircleCheck().size(20).color("green").render();
```

`Icon` implements `JteModel`. You can also pass an icon to a template parameter of type
`gg.jte.Content`. Rendering to a string is unnecessary when composing templates.

`LucideIcons` (backed by `StaticLucideIcon`) is the supported entry point and needs no
`TemplateEngine` setup. To use the generated `DynamicLucideIcon` with the library's
precompiled templates, supply a dedicated engine configured with package name
`io.github.sgruendel.lucide.jte`. Keep your application's template engine separate.
`TemplateEngine` is included through the transitive `gg.jte:jte-runtime` dependency;
precompiled rendering needs no additional JTE dependency.

If your application compiles JTE templates at runtime, such as during development,
add `gg.jte:jte` explicitly. This library does not include that compiler dependency:

```xml
<dependency>
    <groupId>gg.jte</groupId>
    <artifactId>jte</artifactId>
    <version>3.2.5</version>
</dependency>
```

For Gradle, add `implementation("gg.jte:jte:3.2.5")`.

## Styling and attributes

Icons start with Lucide's defaults:

| Option | Default |
| --- | --- |
| `size` | `"24"` |
| `fill` | `"none"` |
| `color` | `"currentColor"` |
| `strokeWidth` | `"2"` |
| `nonScalingStroke` | `false` |
| `attrs` | Empty map |

Fluent methods return new icons: `size`, `fill`, `color`,
`strokeWidth`, `nonScalingStroke`, `attrs`, `attr`, and `cssClass`.
CSS classes use `cssClass(...)` because `class` is a Java keyword.
Both `fill` and `color` must be non-null.

On both `Icon` and `IconOptions`, `size` and `strokeWidth` accept `int`, `double`, or `String`.
`size` sets both width and height. The `IconOptions.size()` and `IconOptions.strokeWidth()`
accessors return `String`, even for numeric inputs.

Numeric inputs must be finite, with a positive size and a nonnegative stroke width.
Strings must be non-null and non-blank. They are escaped for HTML, and the browser
interprets the SVG or CSS value.

```java
lucideCheck().size(16.5).strokeWidth(1.5);
lucideCheck().size("1em").strokeWidth("var(--icon-stroke, 2)");
```

`nonScalingStroke(true)` keeps the on-screen stroke width constant when resizing the icon,
using `vector-effect="non-scaling-stroke"` like Lucide's framework packages.

```java
var icon = lucideCheck()
    .size(16)
    .strokeWidth(2)
    .nonScalingStroke(true)
    .attrs(Map.of("class", "size-4", "role", "img", "aria-label", "Save"))
    .attr("data-action", "save");
```

For shared settings, pass `IconOptions` to an icon helper:

```java
var options = IconOptions.DEFAULT.size(16).cssClass("size-4");
var saveIcon = lucideCheck(options);
var bookIcon = lucideBookOpen(options);
```

`attrs(Map<String, ?>)` merges attributes, replacing previous values with
the same name. `attr` sets a single attribute. Maps are defensively copied,
preserve null values, and cannot be modified through the options; their object
values are not deep-copied. A null map in the record constructor means an empty map.

- String and numeric values become escaped attribute values.
- Boolean `true` emits an attribute without a value.
- Attribute names are validated regardless of their value. Boolean `false` and `null`
  omit otherwise valid attributes.
- Use strings `"true"` and `"false"` for ARIA and `focusable` values.
- `class` is appended to the built-in Lucide classes and rendered once.

Use options for SVG properties such as width, fill, color, and stroke width;
reserve `attrs` for additional attributes such as class, role, ARIA, and data attributes.
Rendering fails for names the icon already sets (`xmlns`, `width`, `height`, `viewBox`,
`fill`, `stroke`, `stroke-width`, `stroke-linecap`, and `stroke-linejoin`), because
browsers would ignore the duplicate. Write `class` in lowercase.
Inline event handler values remain JavaScript code; escaping preserves attribute
syntax and does not make untrusted JavaScript safe.

## Java serialization

`Icon` and `IconOptions` implement `Serializable`, so you can include them in a
session-backed model such as a flash message. Every non-null custom attribute
value must also be serializable. Otherwise, `ObjectOutputStream.writeObject`
throws `NotSerializableException` and the write fails.

An icon stores its factory method name and options. Deserialization looks up
the factory by reflection. If a library upgrade renames or removes the factory,
the icon falls back to `lucideCircleQuestionMark()` with the original styling
and attributes. The rest of the flash message stays intact. If an existing
factory cannot be accessed or invoked, deserialization fails with
`InvalidObjectException` and preserves the cause.

### GraalVM Native Image

The JAR includes reachability metadata for the icon factories, serialized
icons and options, and the binary JTE templates. It covers string and boxed
primitive attribute values. Register your application's session models and
any additional custom attribute types for serialization in your native image.
Java serialization in native images requires GraalVM for JDK 25 or newer.

## Accessibility

Like Lucide's React components, icons render with `aria-hidden="true"` by default,
so screen readers skip decorative icons. Setting any `aria-*`, `role`, or `title`
attribute removes the default. Names are matched case-insensitively.

```java
lucideTrash().attr("role", "img").attr("aria-label", "Delete");  // announced as an image
lucideTrash().attr("aria-hidden", null);                         // neither hidden nor labelled
```

For a standalone icon that conveys meaning, set both `role="img"` and `aria-label`.
Without the role, some screen readers do not announce the label of an inline SVG.

When an icon sits inside a button or link, label the button instead of the icon:

```jte
<button aria-label="Delete">${lucideTrash()}</button>
```

## Rendering notes

The library renders inline SVG; it does not supply CSS or require Lucide JavaScript
in the browser. Utility classes such as `size-4` require your application's CSS.

## Icon versions

Version 1.96.0 provides 2,212 canonical icons from Lucide 1.96.0. The release script
uses the same version for the library and the Lucide package, installing Lucide
and regenerating the icon set when its version changes.
Browse the [Lucide icon catalog](https://lucide.dev/icons/)
to find icon names. Upgrading may rename or remove Java methods when the corresponding
icons change upstream.

## License

Library code is MIT licensed. Lucide icons are ISC licensed, with MIT notices for
icons derived from Feather. The full upstream notice is preserved in
`THIRD-PARTY-LICENSES/LUCIDE.txt` and included in the JAR's `META-INF` directory.
This is an independent integration, not an official Lucide distribution.
