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

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.qishr.cascara.common.diagnostic.Diagnostic.Level;
import io.github.qishr.cascara.common.diagnostic.Reporter;
import io.github.qishr.cascara.common.diagnostic.StandardReporter;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownCodeSpanNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownDocument;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownParagraphNode;

public class MarkdownCodeSpanTests {

    MarkdownAstParser parser;

    @BeforeEach
    void init() {
        Reporter reporter = new StandardReporter().setLevel(Level.TRACE);
        parser = new MarkdownAstParser();
        parser.setReporter(reporter);
    }

    @Test
    void testCodeSpans() {
        // MarkdownAstParser parser = new MarkdownAstParser();
        // 1. Standard code span
        // 2. Space normalization: `  code  ` -> ` code `
        // 3. Double backticks to allow single backticks inside
        String input = "Try `printf()`, `` ` `` and `  spaced  `.";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        List<MarkdownCodeSpanNode> codeNodes = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownCodeSpanNode)
                .map(n -> (MarkdownCodeSpanNode) n)
                .collect(Collectors.toList());

        assertEquals(3, codeNodes.size());
        assertEquals("printf()", codeNodes.get(0).getCode());
        assertEquals("`", codeNodes.get(1).getCode());
        assertEquals(" spaced ", codeNodes.get(2).getCode());
    }

    @Test
    void testCodeSpans2() {
        // Normal, double-delimiter with nested single, and triple-delimiter
        String input = "Use `printf()`, `` ` `` and ``` `` ```.";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        List<MarkdownCodeSpanNode> codeNodes = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownCodeSpanNode)
                .map(n -> (MarkdownCodeSpanNode) n)
                .collect(Collectors.toList());

        assertEquals(3, codeNodes.size());
        assertEquals("printf()", codeNodes.get(0).getCode());
        assertEquals("`", codeNodes.get(1).getCode());
        assertEquals("``", codeNodes.get(2).getCode());
    }

    @Test
    void testNestedBackticks() {
        // Input has a code span delimited by TWO backticks
        // It contains a single backtick as literal text.
        String input = "Here is a backtick: `` ` ``";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        MarkdownCodeSpanNode codeNode = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownCodeSpanNode)
                .map(n -> (MarkdownCodeSpanNode) n)
                .findFirst()
                .orElseThrow();

        // The result should be just the backtick.
        // The outer spaces are stripped per CommonMark rules for `` ` ``
        assertEquals("`", codeNode.getCode());
    }

    @Test
    void testCodeSpanSpaceNormalization() {
        // 1. Double backticks with spaces to wrap a single backtick
        // 2. Spaces that should be preserved (only one on each side is removed)
        // 3. Single space (should not be trimmed if it's the only content)
        String input = "Fixed: `` ` ``, Extended: `  spaced  `, Minimal: ` `";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        List<MarkdownCodeSpanNode> codeNodes = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownCodeSpanNode)
                .map(n -> (MarkdownCodeSpanNode) n)
                .collect(Collectors.toList());

        assertEquals(3, codeNodes.size());

        // `` ` `` -> Strips the outer spaces, leaves the backtick
        assertEquals("`", codeNodes.get(0).getCode());

        // `  spaced  ` -> Strips one space from each side, leaves " spaced "
        assertEquals(" spaced ", codeNodes.get(1).getCode());

        // ` ` -> If it's just a space, it is usually preserved as a single space
        assertEquals(" ", codeNodes.get(2).getCode());
    }

    @Test
    void testCodeSpanSpaceNormalization2() {
        String input = "`` ` `` and `  spaced  `";
        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        List<MarkdownCodeSpanNode> nodes = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownCodeSpanNode)
                .map(n -> (MarkdownCodeSpanNode) n)
                .toList();

        assertEquals("`", nodes.get(0).getCode(), "Double backticks should strip outer spaces");
        assertEquals(" spaced ", nodes.get(1).getCode(), "Should only strip one space from each side");
    }

    @Test
    void testCodeSpanWithOnlySpaces() {
        // 1. One space: should remain " "
        // 2. Two spaces: should remain "  "
        // 3. Three spaces: should remain "   "
        String input = "Single: ` `, Double: `  `, Triple: `   `";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        List<MarkdownCodeSpanNode> nodes = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownCodeSpanNode)
                .map(n -> (MarkdownCodeSpanNode) n)
                .toList();

        assertEquals(3, nodes.size());
        assertEquals(" ", nodes.get(0).getCode(), "Single space should not be stripped");
        assertEquals("  ", nodes.get(1).getCode(), "Double space should not be stripped");
        assertEquals("   ", nodes.get(2).getCode(), "Triple space should not be stripped");
    }
}
