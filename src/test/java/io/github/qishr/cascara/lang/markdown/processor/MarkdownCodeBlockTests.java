// # License & Terms
//
// This file is part of **Cascara**.
//
// **Cascara** is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program. If not, see <https://www.gnu.org/licenses/>.
//
// ---
//
// ## Special Runtime Exception
//
// As a special exception, the copyright holders of this library give you
// permission to link this library with independent modules to produce an
// executable, regardless of the license terms of these independent modules,
// and to copy and distribute the resulting executable under terms of your
// choice, provided that you also meet, for each linked independent module,
// the terms and conditions of the license of that module.
//
// An independent module is a module which is not derived from or based on
// this library. If you modify this library, you may extend this exception
// to your version of the library, but you are not obligated to do so. If
// you do not wish to do so, delete this exception statement from your
// version.


package io.github.qishr.cascara.lang.markdown.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.qishr.cascara.common.diagnostic.Diagnostic.Level;
import io.github.qishr.cascara.common.diagnostic.Reporter;
import io.github.qishr.cascara.common.diagnostic.StandardReporter;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownCodeBlockNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownDocument;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownParagraphNode;

public class MarkdownCodeBlockTests {

    MarkdownAstParser parser;

    @BeforeEach
    void init() {
        Reporter reporter = new StandardReporter().setLevel(Level.TRACE);
        parser = new MarkdownAstParser();
        parser.setReporter(reporter);
    }

    @Test
    void testCodeBlocks() {
        String input = "    var x = *not italic*;\n\n```java\nSystem.out.println(\"Hello\");\n```";

        MarkdownDocument doc = parser.parse(input);

        // 1. Indented Block
        MarkdownCodeBlockNode indented = (MarkdownCodeBlockNode) doc.getChildren().get(0);
        assertTrue(indented.getContent().contains("*not italic*"), "Indented code should be literal");

        // 2. Fenced Block
        MarkdownCodeBlockNode fenced = (MarkdownCodeBlockNode) doc.getChildren().get(1);
        assertEquals("java", fenced.getLanguage());
        assertTrue(fenced.getContent().contains("System.out.println"));
    }

    @Test
    void testCodeBlockBoundaries() {
        // Test 1: Indented code should NOT be part of the preceding paragraph
        // Test 2: Fenced code should NOT be part of the preceding paragraph
        // Test 3: Paragraph continuity should still work for normal lines
        String input = """
                This is a normal paragraph
                that continues here.
                    this_is_indented_code();

                ```java
                this_is_fenced_code();
                ```

                Back to paragraph.""";

        MarkdownDocument doc = parser.parse(input);

        // We expect: Paragraph, CodeBlock (Indented), CodeBlock (Fenced), Paragraph
        assertEquals(4, doc.getChildren().size(), "Should have exactly 4 blocks");

        // Check first paragraph continuity
        MarkdownParagraphNode p1 = (MarkdownParagraphNode) doc.getChildren().get(0);
        // Should contain "This is a normal paragraph" + "that continues here."
        // If it incorrectly swallowed the code, the child count or text would be wrong.

        assertTrue(doc.getChildren().get(1) instanceof MarkdownCodeBlockNode, "Second block must be Indented Code");
        assertTrue(doc.getChildren().get(2) instanceof MarkdownCodeBlockNode, "Third block must be Fenced Code");
    }

    @Test
    void testIndentedCodeLiteralness() {
        // Characters like * and _ should remain literal in code blocks
        String input = "    System.out.println(*not_italic*);";
        MarkdownDocument doc = parser.parse(input);

        MarkdownCodeBlockNode code = (MarkdownCodeBlockNode) doc.getChildren().get(0);
        assertEquals("System.out.println(*not_italic*);", code.getContent().trim());
    }
}
