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

import java.util.Iterator;
import java.util.List;

import io.github.qishr.cascara.common.lang.ast.CommentAstNode;
import io.github.qishr.cascara.common.lang.ast.SequenceAstNode;

public class MarkdownListNode extends MarkdownNode implements SequenceAstNode<MarkdownNode> {
    private final boolean ordered;

    public MarkdownListNode(boolean ordered) {
        this.ordered = ordered;
    }

    public boolean isOrdered() { return ordered; }

    // --- SequenceAstNode Implementation ---

    @Override
    public int size() { return children.size(); }

    @Override
    public MarkdownListNode add(MarkdownNode node) {
        if (!(node instanceof MarkdownListItemNode)) {
            throw new IllegalArgumentException("MarkdownListNode only accepts MarkdownListItemNode");
        }
        children.add((MarkdownNode) node);
        return this;
    }

    @Override
    public MarkdownNode get(int index) { return children.get(index); }

    @Override
    public List<MarkdownNode> getElements() { return children; }

    // @Override
    // public Iterable<MarkdownNode> items() { return children; }

    @Override
    public List<MarkdownNode> getChildren() { return children; }

    @Override
    public List<CommentAstNode> getComments() { return List.of(); }

    @Override
    public SequenceAstNode<MarkdownNode> remove(MarkdownNode node) {
        children.remove(node);
        return this;
    }

    @Override
    public MarkdownListNode remove(int index) {
        children.remove(index);
        return this;
    }

    @Override
    public MarkdownListNode clear() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'clear'");
    }

    /// Returns Iterator instance
    public Iterator<MarkdownNode> iterator() {
        return new SequenceIterator<MarkdownNode>(this);
    }

    static class SequenceIterator<T> implements Iterator<MarkdownNode> {
        MarkdownListNode list;
        int currentIndex = 0;

        // initialize pointer to head of the list for iteration
        public SequenceIterator(MarkdownListNode list) {
            this.list = list;
        }

        // returns false if next element does not exist
        public boolean hasNext() {
            return currentIndex < list.size();
        }

        // return current data and update pointer
        public MarkdownNode next() {
            MarkdownNode data = list.get(currentIndex++);
            return data;
        }

        // implement if needed
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    @Override
    public boolean isEmpty() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'isEmpty'");
    }
}
