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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.github.qishr.cascara.common.diagnostic.StandardReporter;
import io.github.qishr.cascara.common.diagnostic.Diagnostic.Level;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownDocument;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownHeadingNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownLinkNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownParagraphNode;

class InlineParserTests {
    @Test
    void testParagraphContinuity() {
        var parser = new MarkdownAstParser();
        String content = "Line one\nLine two\n\n# Heading";
        MarkdownDocument root = parser.parse(content);

        // Should have 2 elements: 1 Paragraph and 1 Heading
        assertEquals(2, root.size());
        assertInstanceOf(MarkdownParagraphNode.class, root.get(0));
        assertTrue(root.get(1) instanceof MarkdownHeadingNode);
    }

    @Test
    void testLinkParsing() {
        java.util.Map<String, String> references = new java.util.HashMap<>();

        StandardReporter reporter = new StandardReporter().setLevel(Level.TRACE);
        var inlineParser = new InlineParser(reporter, references);
        var tokenizer = new MarkdownTokenizer();
        tokenizer.setReporter(reporter);
        var tokens = tokenizer.tokenize("[Cascara](https://cascara.io)");

        var nodes = inlineParser.parse(tokens);

        assertEquals(1, nodes.size());
        assertTrue(nodes.get(0) instanceof MarkdownLinkNode);
        assertEquals("https://cascara.io", ((MarkdownLinkNode)nodes.get(0)).getReferenceTarget());
        assertEquals("Cascara", nodes.get(0).asString());
    }
}