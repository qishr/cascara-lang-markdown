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

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.qishr.cascara.common.diagnostic.Diagnostic.Level;
import io.github.qishr.cascara.common.diagnostic.Reporter;
import io.github.qishr.cascara.common.diagnostic.StandardReporter;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownBoldNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownDocument;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownEmphasisNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownLinkNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownParagraphNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownSequenceNode;

public class MarkdownLinkTests {
    MarkdownAstParser parser;

    @BeforeEach
    void init() {
        Reporter reporter = new StandardReporter().setLevel(Level.TRACE);
        parser = new MarkdownAstParser();
        parser.setReporter(reporter);
    }

    @Test
    void testLinkWithFormatting() {
        // A link containing bold text
        String content = "[The **Cascara** Project](https://github.com/qishr/cascara)";

        MarkdownDocument root = parser.parse(content);
        MarkdownParagraphNode paragraph = (MarkdownParagraphNode) root.get(0);

        // The paragraph should contain one child: the LinkNode
        assertTrue(paragraph.getChildren().get(0) instanceof MarkdownLinkNode);

        MarkdownLinkNode link = (MarkdownLinkNode) paragraph.getChildren().get(0);
        assertEquals("https://github.com/qishr/cascara", link.getUrl());

        // Check nested formatting in label: [TEXT("The "), BOLD("Cascara"), TEXT(" Project")]
        List<MarkdownNode> labelChildren = link.getChildren();
        assertEquals(3, labelChildren.size());
        assertTrue(labelChildren.get(1) instanceof MarkdownBoldNode ||
                labelChildren.get(1) instanceof MarkdownEmphasisNode);
    }

    @Test
    void testComplexLink() {
        String content = "Check [this **important** link](https://google.com)";

        MarkdownDocument root = parser.parse(content);
        assertInstanceOf(MarkdownParagraphNode.class, root.get(0));
        MarkdownParagraphNode p = (MarkdownParagraphNode) root.get(0);

        // Children: TEXT("Check "), LINK(...)
        assertTrue(p.getChildren().get(1) instanceof MarkdownLinkNode);

        MarkdownLinkNode link = (MarkdownLinkNode) p.getChildren().get(1);
        assertEquals("https://google.com", link.getUrl());

        // Check for nested bold in the link label
        // label children: [TEXT("this "), BOLD("important"), TEXT(" link")]
        boolean hasBold = link.getChildren().stream()
            .anyMatch(n -> n instanceof MarkdownEmphasisNode); // or MarkdownBoldNode
        assertTrue(hasBold, "Link label should contain an emphasis node");
    }

    @Test
    void testReferenceLinks() {
        String content = """
            [Google][1] and [Yahoo].

            [1]: http://google.com "Google Search"
            [Yahoo]: http://yahoo.com
            """;

        MarkdownDocument doc = parser.parse(content);

        // The reference definitions should be consumed as metadata,
        // leaving only 1 paragraph.
        assertEquals(1, doc.size());
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.get(0);

        // Extract links from paragraph
        List<MarkdownLinkNode> links = p.getChildren().stream()
            .filter(n -> n instanceof MarkdownLinkNode)
            .map(n -> (MarkdownLinkNode) n)
            .toList();

        assertEquals(2, links.size());
        assertEquals("http://google.com", links.get(0).getUrl());
        assertEquals("http://yahoo.com", links.get(1).getUrl());
    }
}
