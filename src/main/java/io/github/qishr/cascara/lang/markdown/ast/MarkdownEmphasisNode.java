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


package io.github.qishr.cascara.lang.markdown.ast;

import java.util.ArrayList;
import java.util.List;

public class MarkdownEmphasisNode extends MarkdownNode {
    private final int delimiterCount; // 1 for *, 2 for **
    private final List<MarkdownNode> children = new ArrayList<>();

    public MarkdownEmphasisNode(int delimiterCount) {
        this.delimiterCount = delimiterCount;
    }

    public int getDelimiterCount() {
        return delimiterCount;
    }

    @Override
    public String asString() {
        // Return the inner text without the formatting markers
        return super.asString();
    }


    @Override
    public List<MarkdownNode> getChildren() {
        return children;
    }

    public boolean isBold() {
        // Usually determined by whether the delimiter was ** or __
        // If you store the 'level' or 'count' of delimiters:
        return this.delimiterCount >= 2;
    }

    /**
     * Allows the InlineParser to add nodes (Text, Links, etc.)
     * discovered between the emphasis delimiters.
     */
    public void add(MarkdownNode node) {
        this.children.add(node);
    }
}