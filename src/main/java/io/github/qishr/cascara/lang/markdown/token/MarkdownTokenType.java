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


package io.github.qishr.cascara.lang.markdown.token;

import io.github.qishr.cascara.common.lang.token.TokenCategory;
import io.github.qishr.cascara.common.lang.token.TokenType;

public enum MarkdownTokenType implements TokenType {
    // Structural
    HASH("HASH", TokenCategory.OPERATOR),          // #
    INDENT("INDENT", TokenCategory.WHITESPACE),    // Leading spaces/tabs
    WHITESPACE("WS", TokenCategory.WHITESPACE),    // spaces/tabs
    NEWLINE("NL", TokenCategory.WHITESPACE),      // \n

    // Block Delimiters
    COLON("COLON", TokenCategory.OPERATOR),              // >
    QUOTE("QUOTE", TokenCategory.OPERATOR),              // >
    SINGLE_QUOTE("SINGLE_QUOTE", TokenCategory.OPERATOR),              // >
    LT("LT", TokenCategory.OPERATOR),              // >
    GT("GT", TokenCategory.OPERATOR),              // >
    DASH("DASH", TokenCategory.OPERATOR),          // -
    ASTERISK("ASTERISK", TokenCategory.OPERATOR),  // *
    PLUS("PLUS", TokenCategory.OPERATOR),          // +
    LIST_NUMBER("LIST_NUM", TokenCategory.NUMBER),
    BACKSLASH("BACKSLASH", TokenCategory.OPERATOR),
    EQUALS("EQUALS", TokenCategory.OPERATOR),
    PIPE("PIPE", TokenCategory.OPERATOR),

    // Inline Delimiters
    UNDERSCORE("UNDERSCORE", TokenCategory.OPERATOR),
    BACKTICK("BACKTICK", TokenCategory.OPERATOR),
    BANG("BANG", TokenCategory.OPERATOR),          // !
    BRACKET_OPEN("BRACK_O", TokenCategory.OPERATOR),
    BRACKET_CLOSE("BRACK_C", TokenCategory.OPERATOR),
    PAREN_OPEN("PAREN_O", TokenCategory.OPERATOR),
    PAREN_CLOSE("PAREN_C", TokenCategory.OPERATOR),

    // Data
    TEXT("TEXT", TokenCategory.STRING),
    ESCAPED_CHAR("ESC", TokenCategory.STRING);     // e.g. \*

    private final String id;
    private final TokenCategory category;

    MarkdownTokenType(String id, TokenCategory category) {
        this.id = id;
        this.category = category;
    }

    @Override public String getId() { return id; }
    @Override public TokenCategory getCategory() { return category; }
}

// public enum MarkdownTokenType implements TokenType {
//     // Block types
//     HEADING_PREFIX("HEADING_PREFIX", TokenCategory.KEYWORD), // #, ##, etc.
//     LIST_BULLET("LIST_BULLET", TokenCategory.OPERATOR),      // -, *, +
//     BLOCKQUOTE_PREFIX("BLOCKQUOTE", TokenCategory.OPERATOR), // >

//     // Inline types
//     EMPHASIS_DELIMITER("EMPHASIS", TokenCategory.OPERATOR),  // * or _
//     CODE_FENCE("CODE", TokenCategory.STRING),              // ` or ```
//     LINK_OPEN("LINK_OPEN", TokenCategory.OPERATOR),          // [
//     LINK_CLOSE("LINK_CLOSE", TokenCategory.OPERATOR),        // ]

//     // Content
//     TEXT("TEXT", TokenCategory.STRING),
//     NEWLINE("NEWLINE", TokenCategory.WHITESPACE);

//     private final String id;
//     private final TokenCategory category;

//     MarkdownTokenType(String id, TokenCategory category) {
//         this.id = id;
//         this.category = category;
//     }

//     @Override public String getId() { return id; }
//     @Override public TokenCategory getCategory() { return category; }
// }