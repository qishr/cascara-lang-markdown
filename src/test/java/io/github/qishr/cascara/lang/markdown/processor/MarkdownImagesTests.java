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
import io.github.qishr.cascara.lang.markdown.ast.MarkdownDocument;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownImageNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownParagraphNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownTextNode;

public class MarkdownImagesTests {

    MarkdownAstParser parser;

    @BeforeEach
    void init() {
        Reporter reporter = new StandardReporter().setLevel(Level.TRACE);
        parser = new MarkdownAstParser();
        parser.setReporter(reporter);
    }

    @Test
    void testImages() {
        MarkdownAstParser parser = new MarkdownAstParser();
        String content = "![Alt text](img.png) and ![Ref image][img2]\n\n[img2]: photo.jpg";

        MarkdownDocument doc = parser.parse(content);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.get(0);

        long imageCount = p.getChildren().stream()
            .filter(n -> n instanceof MarkdownImageNode)
            .count();

        assertEquals(2, imageCount);

        MarkdownImageNode img1 = (MarkdownImageNode) p.getChildren().get(0);
        assertEquals("img.png", img1.getUrl());
    }

    @Test
    void testImages2() {
        String input = "Check this: ![Logo](https://qishr.io/logo.png) and a literal ! mark.";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        MarkdownImageNode image = p.getChildren().stream()
                .filter(n -> n instanceof MarkdownImageNode)
                .map(n -> (MarkdownImageNode) n)
                .findFirst()
                .orElseThrow();

        assertEquals("https://qishr.io/logo.png", image.getUrl());
        assertEquals("Logo", image.getAltText());

        // Verify the second '!' is just text
        boolean hasLiteralExclamation = p.getChildren().stream()
                .anyMatch(n -> n instanceof MarkdownTextNode && ((MarkdownTextNode)n).getText().contains("!"));
        assertTrue(hasLiteralExclamation);
    }

    @Test
    void testReferenceImages() {
        String input = "![The Logo][logo]\n\n[logo]: https://qishr.io/img.png";

        MarkdownDocument doc = parser.parse(input);
        MarkdownParagraphNode p = (MarkdownParagraphNode) doc.getChildren().get(0);

        MarkdownImageNode img = (MarkdownImageNode) p.getChildren().get(0);
        assertEquals("https://qishr.io/img.png", img.getUrl());
        assertEquals("The Logo", img.getAltText());
    }
}
