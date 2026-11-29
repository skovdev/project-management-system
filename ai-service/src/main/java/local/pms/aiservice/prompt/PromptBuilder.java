package local.pms.aiservice.prompt;

import java.util.List;
import java.util.ArrayList;

/**
 * Fluent builder for user prompts sent to the AI model. Each call appends one or more lines;
 * {@link #build()} joins them with {@code \n} (no trailing newline). Keeps prompt layout
 * ({@code "Label: value"} fields, numbered lists, empty-list fallbacks) consistent across
 * AI features instead of hand-assembling strings in every service.
 *
 * <p>Not thread-safe; create a new instance per prompt via {@link #create()}.
 */
public final class PromptBuilder {

    private final List<String> lines = new ArrayList<>();

    private PromptBuilder() {
    }

    public static PromptBuilder create() {
        return new PromptBuilder();
    }

    /**
     * Appends a free-text line as-is.
     *
     * @param text the line content
     * @return this builder
     */
    public PromptBuilder line(String text) {
        lines.add(text);
        return this;
    }

    /**
     * Appends a {@code "label: value"} line. A {@code null} value is rendered as {@code "null"},
     * matching plain string concatenation.
     *
     * @param label the field label, e.g. {@code "Task title"}
     * @param value the field value
     * @return this builder
     */
    public PromptBuilder field(String label, Object value) {
        lines.add(label + ": " + value);
        return this;
    }

    /**
     * Appends {@code heading} followed by {@code items} as a 1-based numbered list
     * ({@code "1. item"}). If {@code items} is {@code null} or empty, appends {@code emptyLine}
     * instead, so the model is told explicitly that there is nothing to list.
     *
     * @param heading   the line introducing the list
     * @param items     the list entries
     * @param emptyLine the line used when there are no entries
     * @return this builder
     */
    public PromptBuilder numberedList(String heading, List<String> items, String emptyLine) {
        if (items == null || items.isEmpty()) {
            lines.add(emptyLine);
            return this;
        }
        lines.add(heading);
        for (int i = 0; i < items.size(); i++) {
            lines.add((i + 1) + ". " + items.get(i));
        }
        return this;
    }

    /**
     * @return the prompt, lines joined with {@code \n}
     */
    public String build() {
        return String.join("\n", lines);
    }
}
