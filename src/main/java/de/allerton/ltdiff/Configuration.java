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

package de.allerton.ltdiff;

import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import de.allerton.s_expression.SExpression;
import de.allerton.s_expression.SExpression.Hex;
import de.allerton.s_expression.SExpression.Symbol;

/**
 * The user's settings, kept in ~/.ltdiff as a Lisp S-expression:
 * <pre>
 * (ltdiff-configuration
 *   (highlight
 *     (add (color #x00ffff))
 *     (delete (color red))
 *     ...))
 * </pre>
 * A color is a symbol that names it, such as cyan or light-gray, or an
 * integer 0xRRGGBB, usually written in hexadecimal as #xrrggbb; saving
 * writes #xrrggbb.  Saving keeps whatever else the file holds, but not
 * its comments; a file that could not be read is kept as ~/.ltdiff~.
 */
public final class Configuration
{
  /** The kinds of text that have a highlight color of their own. */
  public enum Highlight
  {
    ADD("add", Color.cyan, "Added to the variant"),
    DELETE("delete", Color.red, "Deleted from the base"),
    MOVE("move", Color.green, "Moved"),
    COPY("copy", Color.yellow, "In the variant more than once"),
    RENAME("rename", Color.magenta, "Renamed"),
    UNCHANGED("unchanged", Color.white, "Unchanged");

    /** The name in the file. */
    public final String key;
    public final Color standard;
    private final String _fallback;

    Highlight(String key, Color standard, String fallback)
    {
      this.key = key;
      this.standard = standard;
      _fallback = fallback;
    }

    /** The name to show for this kind. */
    public String label()
    {
      return Differencer.label("label.highlight_" + key, _fallback);
    }
  }

  private static final String ROOT = "ltdiff-configuration";
  private static final String HIGHLIGHT = "highlight";
  private static final String COLOR = "color";

  /** The colors with a name, keyed by the name without - or _. */
  private static final Map<String, Color> NAMED = Map.ofEntries(
    Map.entry("black", Color.black), Map.entry("blue", Color.blue),
    Map.entry("cyan", Color.cyan), Map.entry("darkgray", Color.darkGray),
    Map.entry("darkgrey", Color.darkGray), Map.entry("gray", Color.gray),
    Map.entry("grey", Color.gray), Map.entry("green", Color.green),
    Map.entry("lightgray", Color.lightGray),
    Map.entry("lightgrey", Color.lightGray),
    Map.entry("magenta", Color.magenta), Map.entry("orange", Color.orange),
    Map.entry("pink", Color.pink), Map.entry("red", Color.red),
    Map.entry("white", Color.white), Map.entry("yellow", Color.yellow));

  private static Configuration _instance;

  private final File _file;
  private final Map<Highlight, Color> _colors = new EnumMap<>(Highlight.class);

  /** What the file held, to keep the parts this class does not know. */
  private List<Object> _forms = new ArrayList<>();

  /** Whether the file could not be read, so that saving keeps a copy. */
  private boolean _unreadable;

  private Configuration(File file)
  {
    _file = file;
    for (Highlight kind : Highlight.values()) _colors.put(kind, kind.standard);
  }

  /**
   * The configuration, read from ~/.ltdiff the first time.  A missing
   * file gives the standard colors; what cannot be read is reported on
   * standard error and left at its standard.
   */
  public static synchronized Configuration get()
  {
    if (_instance == null)
      {
        _instance = new Configuration(new File(System.getProperty("user.home"),
                                               ".ltdiff"));
        _instance.load();
      }
    return _instance;
  }

  public File getFile() { return _file; }

  public synchronized Color getColor(Highlight kind) { return _colors.get(kind); }

  public synchronized void setColor(Highlight kind, Color color)
  {
    _colors.put(kind, color);
  }

  /** All colors, to set them back with setColors. */
  public synchronized Map<Highlight, Color> getColors()
  {
    return new EnumMap<>(_colors);
  }

  public synchronized void setColors(Map<Highlight, Color> colors)
  {
    _colors.putAll(colors);
  }

  private void load()
  {
    try (Reader in = Files.newBufferedReader(_file.toPath(),
                                             StandardCharsets.UTF_8))
      {
        _forms = SExpression.read(in);
      }
    catch (NoSuchFileException | FileNotFoundException missing)
      {
        return;
      }
    catch (IOException e)
      {
        warn(e.getMessage());
        _unreadable = true;
        return;
      }
    for (Object form : _forms)
      {
        if (!SExpression.isList(form, ROOT)) continue;
        for (Object section : rest(form))
          {
            if (!SExpression.isList(section, HIGHLIGHT)) continue;
            for (Object entry : rest(section)) loadHighlight(entry);
          }
      }
  }

  /** Reads one (kind (color c)) of the highlight section. */
  private void loadHighlight(Object entry)
  {
    Highlight kind = entry instanceof List<?> list && !list.isEmpty() &&
      list.get(0) instanceof Symbol name ? kindNamed(name.name()) : null;
    if (kind == null)
      {
        warn("unknown highlight: " + SExpression.write(entry, 0));
        return;
      }
    for (Object property : rest(entry))
      {
        if (!SExpression.isList(property, COLOR)) continue;
        List<?> color = (List<?>)property;
        Color value = color.size() == 2 ? parseColor(color.get(1)) : null;
        if (value == null)
          warn("not a color: " + SExpression.write(property, 0));
        else
          _colors.put(kind, value);
      }
  }

  private static Highlight kindNamed(String name)
  {
    for (Highlight kind : Highlight.values())
      if (kind.key.equals(name)) return kind;
    return null;
  }

  /** The elements of a list after its first, or none. */
  private static List<?> rest(Object form)
  {
    return form instanceof List<?> list && !list.isEmpty()
      ? list.subList(1, list.size()) : List.of();
  }

  /** The color that a symbol names or an integer 0xRRGGBB is, or null. */
  static Color parseColor(Object value)
  {
    if (value instanceof Long rgb)
      return rgb >= 0 && rgb <= 0xffffff ? new Color(rgb.intValue()) : null;
    if (value instanceof Symbol name)
      return NAMED.get(name.name().toLowerCase(Locale.ROOT).replaceAll("[-_]", ""));
    return null;
  }

  /**
   * Writes the configuration to its file, keeping the other parts of what
   * the file held, or a copy of the file as .ltdiff~ if it could not be
   * read.  The file is replaced only when it is written whole.
   */
  public synchronized void save() throws IOException
  {
    List<Object> root = null;
    for (Object form : _forms)
      if (SExpression.isList(form, ROOT)) root = mutable(form);
    if (root == null)
      {
        root = new ArrayList<>(List.of(new Symbol(ROOT)));
        _forms.add(root);
      }
    List<Object> highlight = section(root, HIGHLIGHT);
    for (Highlight kind : Highlight.values())
      {
        List<Object> color = section(section(highlight, kind.key), COLOR);
        color.subList(1, color.size()).clear();
        color.add(new Hex(_colors.get(kind).getRGB() & 0xffffff, 6));
      }

    StringBuilder text = new StringBuilder();
    for (Object form : _forms) text.append(SExpression.write(form, 0)).append('\n');
    Path target = _file.toPath();
    if (_unreadable && Files.exists(target))
      {
        Files.copy(target, target.resolveSibling(target.getFileName() + "~"),
                   StandardCopyOption.REPLACE_EXISTING);
        _unreadable = false;
      }
    Path temporary = target.resolveSibling(target.getFileName() + ".new");
    try (Writer out = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8))
      {
        out.write(text.toString());
      }
    Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
  }

  /** The list in parent that starts with the symbol name, made if missing. */
  private static List<Object> section(List<Object> parent, String name)
  {
    for (Object element : parent.subList(1, parent.size()))
      if (SExpression.isList(element, name)) return mutable(element);
    List<Object> made = new ArrayList<>(List.of(new Symbol(name)));
    parent.add(made);
    return made;
  }

  /** form, a list read from the file, as a list that can be changed. */
  @SuppressWarnings("unchecked")
  private static List<Object> mutable(Object form)
  {
    return (List<Object>)form;  // SExpression reads ArrayLists
  }

  private void warn(String message)
  {
    System.err.println("ltdiff: " + _file + ": " + message);
  }
}
