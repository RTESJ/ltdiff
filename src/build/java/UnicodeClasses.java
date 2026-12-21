/*
 * Writes the lexer rules for the non-ASCII character classes the ltdiff
 * lexers share into the grammars, from the Unicode tables of the Java
 * running it:
 *
 *   java src/build/java/UnicodeClasses.java src/main/antlr/.../*.g
 *
 * Each Java release has the tables of one Unicode version (Java 21 has
 * Unicode 15.0, for example), so a newer Java may put characters added to
 * Unicode since into other classes.  The generated region names the Java
 * it came from, so such a change shows in the diff of the grammars.
 *
 * In each grammar it replaces the lines from "// BEGIN generated Unicode
 * classes" to "// END generated Unicode classes", which must already be
 * there, and leaves everything else alone.
 *
 * Every character from U+0080 to U+FFFE falls in exactly one class:
 *
 *   U_LETTER  letters (L*) and letter numbers (Nl): may start and continue
 *             identifiers, symbols and words
 *   U_MARK    combining marks (M*) and decimal digits (Nd): may continue
 *             them, so accents written as a base letter and a combining mark
 *             stay inside the word
 *   U_PUNCT   punctuation (P*)
 *   U_SPACE   space, line and paragraph separators (Z*)
 *   U_OTHER   everything else: symbols, other numbers, controls, format
 *             characters, surrogates, private use and unassigned code points
 *
 * The lexers work on UTF-16 chars, so a character above U+FFFF arrives as
 * two surrogates, which are in U_OTHER: such characters are accepted, but
 * never part of an identifier or word.  U+FFFF is left out; ANTLR uses it
 * for end of input.
 */

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class UnicodeClasses
{
  enum Kind { U_LETTER, U_MARK, U_PUNCT, U_SPACE, U_OTHER }

  static Kind kind(char c)
  {
    switch (Character.getType(c))
      {
      case Character.UPPERCASE_LETTER:
      case Character.LOWERCASE_LETTER:
      case Character.TITLECASE_LETTER:
      case Character.MODIFIER_LETTER:
      case Character.OTHER_LETTER:
      case Character.LETTER_NUMBER:
	return Kind.U_LETTER;
      case Character.NON_SPACING_MARK:
      case Character.COMBINING_SPACING_MARK:
      case Character.ENCLOSING_MARK:
      case Character.DECIMAL_DIGIT_NUMBER:
	return Kind.U_MARK;
      case Character.CONNECTOR_PUNCTUATION:
      case Character.DASH_PUNCTUATION:
      case Character.START_PUNCTUATION:
      case Character.END_PUNCTUATION:
      case Character.INITIAL_QUOTE_PUNCTUATION:
      case Character.FINAL_QUOTE_PUNCTUATION:
      case Character.OTHER_PUNCTUATION:
	return Kind.U_PUNCT;
      case Character.SPACE_SEPARATOR:
      case Character.LINE_SEPARATOR:
      case Character.PARAGRAPH_SEPARATOR:
	return Kind.U_SPACE;
      default:
	return Kind.U_OTHER;
      }
  }

  /** The ranges of kind in U+0080..U+FFFE, as {first, last} pairs. */
  static List<char[]> ranges(Kind kind)
  {
    List<char[]> ranges = new ArrayList<>();
    int start = -1;
    for (int c = 0x80; c <= 0xFFFF; c++)
      {
	boolean in = (c < 0xFFFF) && (kind((char)c) == kind);
	if (in && start < 0) start = c;
	else if (!in && start >= 0)
	  {
	    ranges.add(new char[] { (char)start, (char)(c - 1) });
	    start = -1;
	  }
      }
    return ranges;
  }

  static String literal(char c) { return String.format("'\\u%04X'", (int)c); }

  static final String BEGIN = "// BEGIN generated Unicode classes";
  static final String END = "// END generated Unicode classes";

  /** An ANTLR 3 grammar starts with "grammar Name;", maybe qualified. */
  static final Pattern ANTLR3 =
    Pattern.compile("(?m)^\\s*((lexer|parser|tree)\\s+)?grammar\\s+\\w+\\s*;");

  /**
   * The rules, from the BEGIN to the END line, as protected rules of
   * ANTLR 2 or fragment rules of ANTLR 3.
   */
  static String rules(boolean antlr3)
  {
    StringBuilder out = new StringBuilder();
    out.append(BEGIN).append(": Unicode tables of Java ")
      .append(Runtime.version().feature()).append(", from\n");
    out.append("// src/build/java/UnicodeClasses.java, which explains them; do not edit.\n");
    for (Kind kind : Kind.values())
      {
	out.append(antlr3 ? "\nfragment\n" : "\nprotected\n")
	  .append(kind).append("\n  : ");
	String separator = "";
	int column = 4;
	for (char[] range : ranges(kind))
	  {
	    String item = (range[0] == range[1]) ? literal(range[0])
	      : literal(range[0]) + ".." + literal(range[1]);
	    if (column + separator.length() + item.length() > 76)
	      {
		out.append("\n  ");
		column = 2;
	      }
	    out.append(separator).append(item);
	    column += separator.length() + item.length();
	    separator = " | ";
	  }
	out.append("\n  ;\n");
      }
    return out.append("\n").append(END).toString();
  }

  public static void main(String[] args) throws IOException
  {
    if (args.length == 0)
      {
	System.err.println("usage: java UnicodeClasses.java grammar.g ...");
	System.exit(1);
      }
    for (String name : args)
      {
	Path file = Path.of(name);
	String text = Files.readString(file);
	String rules = rules(ANTLR3.matcher(text).find());
	int begin = text.indexOf(BEGIN);
	int end = text.indexOf(END);
	if (begin < 0 || end < begin)
	  {
	    System.err.println(name + ": no " + BEGIN + " ... " + END);
	    System.exit(1);
	  }
	Files.writeString(file, text.substring(0, begin) + rules
			  + text.substring(end + END.length()));
	System.err.println("updated " + name);
      }
  }
}
