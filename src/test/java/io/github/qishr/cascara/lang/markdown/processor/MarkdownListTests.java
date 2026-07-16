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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.qishr.cascara.common.diagnostic.Diagnostic.Level;
import io.github.qishr.cascara.common.diagnostic.Reporter;
import io.github.qishr.cascara.common.diagnostic.StandardReporter;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownDocument;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownLinkNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownListItemNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownListNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownParagraphNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownSequenceNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownTextNode;

class MarkdownListTests {

    MarkdownAstParser parser;

    @BeforeEach
    void init() {
        Reporter reporter = new StandardReporter().setLevel(Level.TRACE);
        parser = new MarkdownAstParser();
        parser.setReporter(reporter);
    }

    @Test
    void testSimpleList() {
        String content = "* Item 1\n* Item 2";

        MarkdownDocument root = parser.parse(content);

        // Should contain 1 List
        assertEquals(1, root.size());
        assertTrue(root.get(0) instanceof MarkdownListNode);

        MarkdownListNode list = (MarkdownListNode) root.get(0);
        assertEquals(2, list.size()); // Two items
    }

    @Test
    void testListWithFormatting() {
        String content = "* Item with **bold**";

        MarkdownDocument doc = parser.parse(content);
        MarkdownListNode list = (MarkdownListNode)doc.get(0);
        MarkdownListItemNode item = (MarkdownListItemNode) list.get(0);

        // The first block in the item should be a paragraph
        MarkdownSequenceNode itemContent = item;
        assertInstanceOf(MarkdownParagraphNode.class, itemContent.get(0));
    }

    @Test
    void testNestedList() {
        // Two-level nested list
        String content = """
            * Parent
              * Child
            """;

        MarkdownDocument root = parser.parse(content);

        // 1. Root contains one list
        MarkdownListNode parentList = (MarkdownListNode) root.get(0);
        assertEquals(1, parentList.size());

        // 2. First Item of parent list contains a Paragraph AND a Nested List
        MarkdownListItemNode parentItem = (MarkdownListItemNode) parentList.get(0);
        MarkdownSequenceNode itemContent = parentItem;

        // itemContent should have: [ParagraphNode("Parent"), MarkdownListNode]
        assertTrue(itemContent.get(0) instanceof MarkdownParagraphNode, "First element should be the text 'Parent'");
        assertTrue(itemContent.get(1) instanceof MarkdownListNode, "Second element should be the nested child list");

        // 3. Check the child list
        MarkdownListNode childList = (MarkdownListNode) itemContent.get(1);
        assertEquals(1, childList.size());

        MarkdownListItemNode childItem = (MarkdownListItemNode) childList.get(0);
        // Verify child text
        MarkdownParagraphNode childText = (MarkdownParagraphNode) childItem.get(0);
    }

    @Test
    void testMixedOrderedNestedList() {
        // Unordered parent with an ordered child
        String content = """
            * Unordered
              1. Ordered
            """;

        MarkdownDocument doc = parser.parse(content);
        MarkdownListNode parentList = (MarkdownListNode) ((MarkdownSequenceNode)doc).get(0);
        MarkdownListItemNode parentItem = (MarkdownListItemNode) parentList.get(0);

        MarkdownListNode childList = (MarkdownListNode) parentItem.get(1);

        // Verify types
        assertTrue(!parentList.isOrdered(), "Parent list should be unordered (*)");
        assertTrue(childList.isOrdered(), "Child list should be ordered (1.)");
    }

    @Test
    void testDeeplyNestedList() {
        String content = """
            * Level 1
              * Level 2
                * Level 3
            """;

        MarkdownDocument root = parser.parse(content);

        // Navigate to Level 3
        MarkdownListNode list1 = (MarkdownListNode) root.get(0);
        MarkdownListItemNode item1 = (MarkdownListItemNode) list1.get(0);

        MarkdownListNode list2 = (MarkdownListNode) item1.get(1);
        MarkdownListItemNode item2 = (MarkdownListItemNode) list2.get(0);

        MarkdownListNode list3 = (MarkdownListNode) item2.get(1);
        assertEquals(1, list3.size());

        MarkdownListItemNode item3 = (MarkdownListItemNode) list3.get(0);
        MarkdownParagraphNode textNode = (MarkdownParagraphNode) item3.get(0);
        // Verify Level 3 text exists
        assertTrue(textNode.getChildren().size() > 0);
    }

    @Test
    void testListThenParagraph() {
        // A list followed by a paragraph that is NOT indented
        String content = """
            * Item 1

            New Paragraph
            """;

        MarkdownDocument root = parser.parse(content);

        // Should be [ListNode, MarkdownScalarNode]
        assertEquals(2, root.size());
        assertInstanceOf(MarkdownListNode.class, root.get(0));
        assertInstanceOf(MarkdownParagraphNode.class, root.get(1));
    }

    @Test
    void testAutolinks() {
        String input = "Contact <support@example.com> or visit <https://docs.qishr.io> or <div>";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        List<MarkdownLinkNode> links = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownLinkNode)
                .map(n -> (MarkdownLinkNode) n)
                .collect(Collectors.toList());

        assertEquals(2, links.size(), "Should have found exactly two autolinks");
        assertEquals("support@example.com", links.get(0).getUrl());
        assertEquals("https://docs.qishr.io", links.get(1).getUrl());

        // Ensure the <div> was treated as text, not a link
        boolean foundDiv = p.getChildren().stream()
                .anyMatch(n -> n instanceof MarkdownTextNode && ((MarkdownTextNode)n).getText().contains("div"));
        assertTrue(foundDiv, "The <div> tag should remain as text if not a valid URL/email");
    }

    @Test
    void testTaskLists() {
        String input = """
                - [ ] Todo
                - [x] Done
                - Standard item""";

        MarkdownDocument doc = parser.parse(input);
        MarkdownListNode list = (MarkdownListNode) doc.getChildren().get(0);

        MarkdownListItemNode item1 = (MarkdownListItemNode) list.getChildren().get(0);
        assertTrue(item1.isTask());
        assertFalse(item1.isCompleted());

        MarkdownListItemNode item2 = (MarkdownListItemNode) list.getChildren().get(1);
        assertTrue(item2.isTask());
        assertTrue(item2.isCompleted());

        MarkdownListItemNode item3 = (MarkdownListItemNode) list.getChildren().get(2);
        assertFalse(item3.isTask());
    }
}