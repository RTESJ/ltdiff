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

package de.allerton.analysis.parser.java.symtab;

/** This interface defines some constants for the Modifiers class and some
 ** others that are used as ID for special nodes in the parse-tree.  */
public interface Constants
{
  final static int MOD_DEFAULT=0;
  final static int MOD_PRIVATE=1;
  final static int MOD_PUBLIC=2;
  final static int MOD_PROTECTED=4;
  final static int MOD_STATIC=8;
  final static int MOD_FINAL=16;

  //      final static int LOWEST_ANTLR_ID              = -1;
  //      final static int INODE_EXPRESSION           = LOWEST_ANTLR_ID - 19;
  //      final static int INODE_ASSIGNMENT_EXPR      = LOWEST_ANTLR_ID - 20;
  //      final static int INODE_COND_TEST_EXPR = LOWEST_ANTLR_ID - 21;
  //      final static int INODE_LOGICAL_EXPR           = LOWEST_ANTLR_ID - 22;
  //      final static int INODE_INCL_OR_EXPR           = LOWEST_ANTLR_ID - 23;
  //      final static int INODE_EXCL_OR_EXPR           = LOWEST_ANTLR_ID - 24;
  //      final static int INODE_AND_EXPR               = LOWEST_ANTLR_ID - 25;
  //      final static int INODE_EQUAL_EXPR             = LOWEST_ANTLR_ID - 26;
  //      final static int INODE_REL_EXPR               = LOWEST_ANTLR_ID - 27;
  //      final static int INODE_SHIFT_EXPR             = LOWEST_ANTLR_ID - 28;
  //      final static int INODE_ADD_EXPR               = LOWEST_ANTLR_ID - 29;
  //      final static int INODE_MULT_EXPR              = LOWEST_ANTLR_ID - 30;
  //      final static int INODE_CAST_EXPR              = LOWEST_ANTLR_ID - 31;
  //      final static int INODE_POSTFIX_EXPR           = LOWEST_ANTLR_ID - 32;
  //      final static int INODE_PRIMARY_EXPR           = LOWEST_ANTLR_ID - 33;
  //      final static int INODE_NEW_EXPR               = LOWEST_ANTLR_ID - 34;
  //      final static int INODE_UNARY_EXPR             = LOWEST_ANTLR_ID - 35;
  //      final static int INODE_INSTANCE_EXPR  = LOWEST_ANTLR_ID - 36;
  //      final static int INODE_PARAMETER_LIST = LOWEST_ANTLR_ID - 37;
  //      final static int INODE_CONSTANT               = LOWEST_ANTLR_ID - 38;
}
