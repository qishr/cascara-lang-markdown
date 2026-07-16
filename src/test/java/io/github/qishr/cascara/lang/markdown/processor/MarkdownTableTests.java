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

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.qishr.cascara.common.diagnostic.Diagnostic.Level;
import io.github.qishr.cascara.common.diagnostic.Reporter;
import io.github.qishr.cascara.common.diagnostic.StandardReporter;
import io.github.qishr.cascara.lang.markdown.ast.Alignment;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownDocument;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownTableCellNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownTableNode;

public class MarkdownTableTests {

        MarkdownAstParser parser;

    @BeforeEach
    void init() {
        Reporter reporter = new StandardReporter().setLevel(Level.TRACE);
        parser = new MarkdownAstParser();
        parser.setReporter(reporter);
    }

    @Test
    void testSimpleTable() {
        String input = """
                | Header A | Header B |
                |----------|----------|
                | Cell 1   | Cell 2   |
                | Cell 3   | Cell 4   |""";

        MarkdownDocument doc = parser.parse(input);

        assertTrue(doc.getChildren().get(0) instanceof MarkdownTableNode, "First block should be a table");
        MarkdownTableNode table = (MarkdownTableNode) doc.getChildren().get(0);

        assertEquals(3, table.getRows().size()); // 1 Header + 2 Body rows
        assertEquals(2, table.getRows().get(0).getCells().size()); // 2 columns
    }

    @Test
    void testTableWithPipes() {
        // Testing both "contained" pipes and "open" pipes
        String input = """
                | Header 1 | Header 2 |
                | --- | --- |
                | Row 1 | Row 2 |
                Row 3 | Row 4"""; // Last line doesn't have leading/trailing pipes

        MarkdownDocument doc = parser.parse(input);

        MarkdownTableNode table = (MarkdownTableNode) doc.getChildren().get(0);
        assertEquals(3, table.getRows().size(), "Should have header + 2 data rows");

        // Check that Row 3 | Row 4 still parsed as 2 cells
        assertEquals(2, table.getRows().get(2).getCells().size());
    }

@Test
void testTableAlignment() {
    String input = """
            | Left | Center | Right |
            |:--- | :---: | ---:|
            | 1 | 2 | 3 |""";

    MarkdownDocument doc = parser.parse(input);
    MarkdownTableNode table = (MarkdownTableNode) doc.getChildren().get(0);

    List<MarkdownTableCellNode> headerCells = table.getRows().get(0).getCells();
    assertEquals(Alignment.LEFT, headerCells.get(0).getAlignment());
    assertEquals(Alignment.CENTER, headerCells.get(1).getAlignment());
    assertEquals(Alignment.RIGHT, headerCells.get(2).getAlignment());
}
}
