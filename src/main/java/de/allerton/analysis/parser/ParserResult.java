/*----------------------------------------------------------------------*
 *                                                                      *
 * Copyright Dr. James J. Hunt 1997--2027                               *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package, derived from    *
 * the author's Doctoral Thesis.                                        *
 *                                                                      *
 * LTDiff is free software. You may redistribute it, modify it under    *
 * the terms of the GNU General Public License as published by the      *
 * Free Software Foundation, either version 3 of the License.           *
 *                                                                      *
 * LTDiff is distributed in the hope that it will be useful, but        *
 * WITHOUT ANY WARRANTY; without even the implied warranty of           *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU     *
 * General Public License for more details.                             *
 *                                                                      *
 * You should have received a copy of the GNU General Public License    *
 * along with Foobar. If not, see <https://www.gnu.org/licenses/>.      *
 *                                                                      *
 *----------------------------------------------------------------------*/

package de.allerton.analysis.parser;

import java.util.ArrayList;
import java.util.List;

import de.allerton.analysis.suffix.ChunkList;

public class ParserResult implements java.io.Serializable {
    private ChunkList chunks;
    private TokenAST tree;
    private SymbolTable table;

    public ParserResult() { this(null,null,null); }
    public ParserResult(ChunkList chunks, TokenAST tree, SymbolTable table) {
      this.chunks = chunks;
      this.tree = tree;
      this.table = table;
    }

    public ChunkList getChunks() {return chunks;}
    public void setChunks(ChunkList chunks) {this.chunks = chunks; }

    public SymbolTable getTable() {return table;}
    public void setTable(SymbolTable table) {this.table = table; }

    public TokenAST getTree() {return tree;}
    public void setTree(TokenAST tree) {this.tree = tree; }

    private List<SyntaxError> errors = new ArrayList<>();

    /** The syntax errors of the file, in the order they were found. */
    public List<SyntaxError> getErrors() { return errors; }
    public void setErrors(List<SyntaxError> errors) { this.errors = errors; }
}
