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

package de.allerton.s_expression;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes Lisp S-expressions: lists in parentheses, symbols,
 * strings in double quotes, integers, also in hexadecimal, octal or
 * binary as #x1f, #o17 or #b101, and floating point numbers; a semicolon
 * starts a comment to the end of the line.  A list is a List, a symbol a
 * Symbol, a string a String, an integer a Long and a floating point
 * number a Double.  A Hex writes an integer in hexadecimal.
 */
public final class SExpression
{
  /** A symbol, such as ltdiff-configuration. */
  public record Symbol(String name)
  {
    @Override
    public String toString() { return name; }
  }

  /** An integer to write in hexadecimal, with at least digits digits. */
  public record Hex(long value, int digits)
  {
    @Override
    public String toString()
    {
      return (value < 0 ? "#x-" : "#x") +
        String.format("%0" + digits + "x", Math.abs(value));
    }
  }

  /** An S-expression that cannot be read, with the line where it fails. */
  public static class SyntaxError extends IOException
  {
    private static final long serialVersionUID = 1L;

    public SyntaxError(int line, String message)
    {
      super(line + ": " + message);
    }
  }

  /** The longest list written on one line. */
  private static final int LINE_WIDTH = 72;

  private final Reader _in;
  private int _next;            // the next character, or -1 at the end
  private int _line = 1;

  private SExpression(Reader in) throws IOException
  {
    _in = in;
    _next = in.read();
  }

  /** The expressions of in, in order. */
  public static List<Object> read(Reader in) throws IOException
  {
    SExpression reader = new SExpression(in);
    List<Object> forms = new ArrayList<>();
    while (reader.skipSpace() >= 0) forms.add(reader.readForm());
    return forms;
  }

  /** Whether form is a list that starts with the symbol name. */
  public static boolean isList(Object form, String name)
  {
    return form instanceof List<?> list && !list.isEmpty() &&
      list.get(0) instanceof Symbol symbol && symbol.name().equals(name);
  }

  /**
   * form as text, indented by indent: a list that fits on the line stays
   * on one line, otherwise each element after the first starts a line of
   * its own, indented two more.
   */
  public static String write(Object form, int indent)
  {
    StringBuilder out = new StringBuilder();
    write(form, indent, out);
    return out.toString();
  }

  private static void write(Object form, int indent, StringBuilder out)
  {
    String flat = flat(form);
    if (!(form instanceof List<?> list) || list.size() < 2 ||
        indent + flat.length() <= LINE_WIDTH)
      {
        out.append(flat);
        return;
      }
    out.append('(').append(flat(list.get(0)));
    for (Object element : list.subList(1, list.size()))
      {
        out.append('\n').append(" ".repeat(indent + 2));
        write(element, indent + 2, out);
      }
    out.append(')');
  }

  /** form as text on one line. */
  private static String flat(Object form)
  {
    if (form instanceof List<?> list)
      {
        StringBuilder out = new StringBuilder("(");
        for (Object element : list)
          {
            if (out.length() > 1) out.append(' ');
            out.append(flat(element));
          }
        return out.append(')').toString();
      }
    if (form instanceof String string)
      {
        return '"' + string.replace("\\", "\\\\").replace("\"", "\\\"")
          .replace("\n", "\\n").replace("\t", "\\t") + '"';
      }
    return String.valueOf(form);
  }

  /** Skips white space and comments; returns the next character, or -1. */
  private int skipSpace() throws IOException
  {
    while (true)
      {
        if (_next == ';')
          {
            while (_next >= 0 && _next != '\n') advance();
          }
        else if (_next >= 0 && Character.isWhitespace(_next))
          {
            advance();
          }
        else
          {
            return _next;
          }
      }
  }

  private void advance() throws IOException
  {
    if (_next == '\n') _line++;
    _next = _in.read();
  }

  private Object readForm() throws IOException
  {
    int first = skipSpace();
    if (first == '(')
      {
        int line = _line;
        advance();
        List<Object> list = new ArrayList<>();
        while (skipSpace() != ')')
          {
            if (_next < 0) throw new SyntaxError(line, "unclosed (");
            list.add(readForm());
          }
        advance();
        return list;
      }
    if (first == ')') throw new SyntaxError(_line, "unexpected )");
    if (first == '"') return readString();
    return readAtom();
  }

  private String readString() throws IOException
  {
    int line = _line;
    advance();
    StringBuilder text = new StringBuilder();
    while (_next != '"')
      {
        if (_next < 0) throw new SyntaxError(line, "unclosed string");
        if (_next == '\\')
          {
            advance();
            if (_next < 0) throw new SyntaxError(line, "unclosed string");
            text.append(_next == 'n' ? '\n' : _next == 't' ? '\t' : (char)_next);
          }
        else
          {
            text.append((char)_next);
          }
        advance();
      }
    advance();
    return text.toString();
  }

  private Object readAtom() throws IOException
  {
    StringBuilder text = new StringBuilder();
    while (_next >= 0 && !Character.isWhitespace(_next) &&
           "()\";".indexOf(_next) < 0)
      {
        text.append((char)_next);
        advance();
      }
    String atom = text.toString();
    if (atom.matches("#[xXoObBdD][-+]?\\p{XDigit}+"))
      {
        int radix = switch (Character.toLowerCase(atom.charAt(1)))
          {
            case 'x' -> 16;
            case 'o' -> 8;
            case 'b' -> 2;
            default -> 10;
          };
        try { return Long.valueOf(atom.substring(2), radix); }
        catch (NumberFormatException e)
          {
            throw new SyntaxError(_line, "not a number: " + atom);
          }
      }
    if (atom.matches("[-+]?\\d+"))
      {
        try { return Long.valueOf(atom); }
        catch (NumberFormatException e)
          {
            throw new SyntaxError(_line, "number too large: " + atom);
          }
      }
    if (atom.matches("[-+]?(\\d+\\.\\d*|\\.\\d+|\\d+(?=[eE]))"
                     + "([eE][-+]?\\d+)?"))
      return Double.valueOf(atom);
    if (atom.startsWith("#"))
      throw new SyntaxError(_line, "unknown # syntax: " + atom);
    return new Symbol(atom);
  }
}
