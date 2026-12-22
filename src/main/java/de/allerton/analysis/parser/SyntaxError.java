package de.allerton.analysis.parser;

import java.util.ArrayList;
import java.util.List;

/**
 * A syntax error that a lexer or parser found in a file: where it is and
 * what the recognizer said.
 *
 * The lexers and parsers report their errors to the list of the file that
 * the current thread parses, which Language.parse opens with collect()
 * and closes with collected().  Outside of it, errors are only printed.
 */
public class SyntaxError implements java.io.Serializable
{
  private static final long serialVersionUID = 1L;

  private static final ThreadLocal<List<SyntaxError>> CURRENT =
    new ThreadLocal<>();

  private final int _position;
  private final int _line;
  private final String _message;

  /**
   * An error at the character with index position, on line (counted from
   * 1), with message, which starts with the line and column.
   */
  public SyntaxError(int position, int line, String message)
  {
    _position = position;
    _line = line;
    _message = message;
  }

  /** The index of the character of the error in the file, or -1. */
  public int getPosition() { return _position; }

  /** The line of the error, counted from 1. */
  public int getLine() { return _line; }

  /** The message, which starts with the line and column. */
  public String getMessage() { return _message; }

  public String toString() { return _message; }

  /** Collect the errors this thread reports from now on in a new list. */
  public static void collect() { CURRENT.set(new ArrayList<SyntaxError>()); }

  /** The errors collected since collect(), which ends collecting. */
  public static List<SyntaxError> collected()
  {
    List<SyntaxError> errors = CURRENT.get();
    CURRENT.remove();
    return (errors == null) ? new ArrayList<SyntaxError>() : errors;
  }

  /** Report error, to the list of this thread if it collects errors. */
  public static void report(SyntaxError error)
  {
    List<SyntaxError> errors = CURRENT.get();
    if (errors != null) errors.add(error);
  }
}
