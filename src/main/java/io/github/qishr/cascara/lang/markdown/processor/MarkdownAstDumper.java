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

import io.github.qishr.cascara.lang.markdown.ast.MarkdownCodeSpanNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownHeadingNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownLinkNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownListItemNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownNode;
import io.github.qishr.cascara.lang.markdown.ast.MarkdownTextNode;

public class MarkdownAstDumper {

    public static String dump(MarkdownNode root) {
        StringBuilder sb = new StringBuilder();
        dumpNode(root, sb, 0);
        return sb.toString();
    }

    private static void dumpNode(MarkdownNode node, StringBuilder sb, int depth) {
        // Indentation for the tree structure
        sb.append("  ".repeat(depth));

        // Node Type and basic info
        sb.append("[").append(node.getClass().getSimpleName()).append("]");

        // Add specific details based on node type
        if (node instanceof MarkdownTextNode n) {
            sb.append(" text=\"").append(n.getText()).append("\"");
        } else if (node instanceof MarkdownHeadingNode n) {
            sb.append(" level=").append(n.getLevel());
        } else if (node instanceof MarkdownListItemNode n) {
            sb.append(" (task=").append(n.isTask())
              .append(", checked=").append(n.isCompleted()).append(")");
        } else if (node instanceof MarkdownLinkNode n) {
            sb.append(" url=").append(n.getUrl());
        } else if (node instanceof MarkdownCodeSpanNode n) {
            sb.append(" content=\"").append(n.getContent()).append("\"");
        }

        sb.append("\n");

        // Recurse into children
        if (node.getChildren() != null) {
            for (MarkdownNode child : node.getChildren()) {
                dumpNode(child, sb, depth + 1);
            }
        }
    }
}