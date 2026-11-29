package local.pms.aiservice.prompt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PromptBuilderTest {

    @Test
    @DisplayName("build returns an empty string when nothing was appended")
    void should_returnEmptyString_when_nothingAppended() {
        assertThat(PromptBuilder.create().build()).isEmpty();
    }

    @Test
    @DisplayName("field renders 'label: value' and lines are joined with \\n without a trailing newline")
    void should_joinFieldsWithNewline_when_multipleFields() {
        var prompt = PromptBuilder.create()
                .field("Task title", "Login")
                .field("Task description", "Allow users to log in")
                .build();

        assertThat(prompt).isEqualTo("Task title: Login\nTask description: Allow users to log in");
    }

    @Test
    @DisplayName("field renders a null value as 'null', matching string concatenation")
    void should_renderNull_when_fieldValueIsNull() {
        assertThat(PromptBuilder.create().field("Task description", null).build())
                .isEqualTo("Task description: null");
    }

    @Test
    @DisplayName("line appends text verbatim")
    void should_appendTextVerbatim_when_line() {
        assertThat(PromptBuilder.create().line("Generate something: X").build())
                .isEqualTo("Generate something: X");
    }

    @Test
    @DisplayName("numberedList renders the heading followed by 1-based numbered items")
    void should_renderNumberedItems_when_listHasItems() {
        var prompt = PromptBuilder.create()
                .numberedList("Items:", List.of("first", "second"), "Items: none")
                .build();

        assertThat(prompt).isEqualTo("Items:\n1. first\n2. second");
    }

    @Test
    @DisplayName("numberedList renders only the empty line when the list is empty")
    void should_renderEmptyLine_when_listIsEmpty() {
        assertThat(PromptBuilder.create().numberedList("Items:", List.of(), "Items: none").build())
                .isEqualTo("Items: none");
    }

    @Test
    @DisplayName("numberedList renders only the empty line when the list is null")
    void should_renderEmptyLine_when_listIsNull() {
        assertThat(PromptBuilder.create().numberedList("Items:", null, "Items: none").build())
                .isEqualTo("Items: none");
    }
}
