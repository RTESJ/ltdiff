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

package de.allerton.analysis.parser.c.symtab;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class provides a fast reference between symbol values and symbol
 * keys.
 */

public class SymbolTable
{
  public final static int GLOBAL_VISIBILITY = 0;
  public final static int MODULE_VISIBILITY = 1;
  public final static int OBJECT_VISIBILITY = 2;
  public final static int LOCAL_VISIBILITY = 3;
  public final static int FILE_VISIBILITY = 4;

  private int _base = 0;
  private SymbolTable _parent = null;

  protected boolean _read_only = false;
  protected ArrayList<Descriptor> _symbols = new ArrayList<>();
  protected HashMap<String, Integer> _identifiers = new HashMap<>();

  public SymbolTable() {}

  public SymbolTable(SymbolTable parent)
  {
    _parent = parent;
    _base = parent._symbols.size();
    parent._read_only = true;
  }

  public synchronized String getSymbolName(int id)
       throws ArrayIndexOutOfBoundsException
  {
    if (id > (_base + _symbols.size()))
      throw new ArrayIndexOutOfBoundsException("Bad Symbol ID");
    else if (id > _base)
      return _symbols.get(id - _base)._name;
    else if (_parent == null)
      throw new ArrayIndexOutOfBoundsException("Bad Symbol ID");
    else
      return _parent.getSymbolName(id);
  }

  public synchronized int getSymbolIdentifier(String name)
  {
    Integer value = _identifiers.get(name);

    if (value != null) return value.intValue();
    else if (_parent != null) return _parent.getSymbolIdentifier(name);
    else return -1;
  }

  public int defineSymbol(String name, int visibility)
  {
    return defineSymbol(name, visibility, null);
  }

  public synchronized
  int defineSymbol(String name, int visibility, String alias)
  {
    int id = getSymbolIdentifier(name);

    if (_read_only)
      throw new IllegalAccessError("Symbol Table is not Writable");
    else if (id > -1)
      return id;
    else
      {
        id = _base + _symbols.size();
        _symbols.add(new Descriptor(name, visibility, alias));
        _identifiers.put(name, Integer.valueOf(id));
        return id;
      }
  }

  public String toString()
  {
    String result = "[Symbol Table";
    for (int i = 0; i < _symbols.size(); i++)
      result += "\n\t" + i + "\t" + _symbols.get(i);
    return result + "]";
  }

  protected class Descriptor
  {
    protected String _name;
    protected int _visibility;
    protected String _alias;

    protected Descriptor(String name, int visibility, String alias)
    {
      _name = name; _visibility = visibility; _alias = alias;
    }

    public String getName() { return _name; }
    public int getVisibility() { return _visibility; }
    public String getAlias() { return _alias; }

    public String toString()
    {
      switch (_visibility)
        {
        case GLOBAL_VISIBILITY: return "Global " + _name;
        case MODULE_VISIBILITY: return "Module " + _name;
        case OBJECT_VISIBILITY: return "Object " + _name;
        case LOCAL_VISIBILITY:  return "Local  " + _name;
        case FILE_VISIBILITY:   return "File   " + _name;
        default:                return "?????? " + _name;
        }
    }
  }
}
