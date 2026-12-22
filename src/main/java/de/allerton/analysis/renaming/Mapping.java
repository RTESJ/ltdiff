/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.analysis package.               *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1999--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/renaming/Mapping.java.rca $
 * $Revision: 1.18 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:27 2009 $
 * $State: Released $
 */

package de.allerton.analysis.renaming; 

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;

import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.parser.Reference;
import de.allerton.analysis.parser.Symbol;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.Difference;

/** This class maps names fron one SymbolTable to another one */
public class Mapping
{
  private String _language;
  private SymbolTable _base;
  private SymbolTable _variant;
  private HashMap<Definition, Definition> _base_to_variant_map;
  private HashMap<Definition, Definition> _variant_to_base_map;
  private HashMap<Reference, Reference> _reference_map;
  private HashSet<Definition> _removed;

  public Mapping(SymbolTable base, SymbolTable variant)
  {
    this(base, variant, null);
  }

  public Mapping(SymbolTable base, SymbolTable variant, String language)
  {
    _base = base;
    _variant = variant;
    _language = language;
    _base_to_variant_map = new HashMap<>();
    _variant_to_base_map = new HashMap<>();
    _reference_map = new HashMap<>();
    _removed = new HashSet<>();
  }

  public String getLanguage() { return _language; }
  public void setLanguage(String language) { _language = language; }
  //public SymbolTable getBase() { return _base; }
  //public SymbolTable getVariant() { return _variant; }

  public void addMapping(Definition from, Definition to)
  {
    if (to == null)
      _removed.add(from);
    else
      {
        _base_to_variant_map.put(from, to);
        _variant_to_base_map.put(to, from);
        _removed.remove(from);
      }
  }

  public void addMapping(Definition from) { _removed.add(from); }

  public void addMapping(Reference from, Reference to)
  {
    _reference_map.put(to, from);
  }

  public final Reference variantToBase(Reference key)
  {
    return _reference_map.get(key);
  }

  public final Definition variantToBase(Definition key)
  {
    return _variant_to_base_map.get(key);
  }

  public final Definition baseToVariant(Definition key)
  {
    return _base_to_variant_map.get(key);
  }

  private class AtomPositionComparator implements Comparator<Symbol>
  {
    public int compare(Symbol symbol_1, Symbol symbol_2)
    {
      int position_1 = symbol_1.getAtom().getPosition();
      int position_2 = symbol_2.getAtom().getPosition();
      if (position_1 == position_2) return 0;
      else if (position_1 < position_2) return -1;
      else return 1;
    }
  }

  public void insertRenamed(Difference difference,
                            final Map<Symbol, String> map)
  {
    Difference.Block block = (Difference.Block)difference.getFirst();
    for (Symbol symbol : map.keySet())
      {
        try
          {
            Symbol base;
            Atom atom = symbol.getAtom();
            while (!block.contains(atom))
              block = (Difference.Block)block.getNext();
            if (symbol instanceof Definition)
              {
                base = variantToBase((Definition)symbol);
                block = block.insertRename(atom, base.getAtom(),
                                           map.get(symbol));
              }
            else if (null == (base = variantToBase((Reference)symbol)))
              block = block.insertRename(atom, null, map.get(symbol));
            else
              block = block.insertRename(atom, base.getAtom(),
                                         map.get(symbol));
          }
        catch (NullPointerException error) {}
      }
  }

  public void insertRenamed(Difference difference)
  {
    TreeMap<Symbol, String> map = new TreeMap<>(new AtomPositionComparator());

    for (Definition to : _variant_to_base_map.keySet())
      {
        Definition from = variantToBase(to);
        if (!from.getName().equals(to.getName()))
          {
            put(map, to, to.getName());
            addReferences(map, to, to.getName());
          }
      }
    insertRenamed(difference, map);
  }

  public void insertRenamed(Difference difference, Mapping mapping)
  {
    TreeMap<Symbol, String> map = new TreeMap<>(new AtomPositionComparator());

    for (Definition to : _variant_to_base_map.keySet())
      {
        Definition from = variantToBase(to);
        if (!from.getName().equals(to.getName()))
          {
            Definition other = mapping.baseToVariant(from);
            if (other != null)
              {
                put(map, other, to.getName());
                addReferences(map, other, to.getName());
              }
          }
      }
    insertRenamed(difference, map);
  }

  private static
    void addReferences(TreeMap<Symbol, String> map, Definition definition,
                       String name)
  {
    ArrayList<Reference> references = definition.getReferences();
    if (references != null)
      for (Reference reference : references)
        put(map, reference, name);
  }

  /**
   * Put symbol with name into map, unless it has no token, as a symbol a
   * syntax error left without its name: no token, nothing to mark.
   */
  private static void put(TreeMap<Symbol, String> map, Symbol symbol,
                          String name)
  {
    if (symbol.getAtom() != null) map.put(symbol, name);
  }

  public String toString()
  {
    String result = "Renaming: (" + _language + ")";
    for (Definition to : _variant_to_base_map.keySet())
      {
        Definition from = variantToBase(to);
        if (!from.getName().equals(to.getName()))
          result += "\n " + from + " => " + to;
      }
    for (Definition gone : _removed)
      result += "\n  Removed: " + gone;
    return result + "\ndone";
  }
}
