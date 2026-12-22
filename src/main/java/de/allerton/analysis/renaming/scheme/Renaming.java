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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/renaming/scheme/Renaming.java.rca $
 * $Revision: 1.15 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:27 2009 $
 * $State: Released $
 */
package de.allerton.analysis.renaming.scheme;

import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.scheme.symtab.Variable;
import de.allerton.analysis.renaming.DefinitionFact;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.Difference;

/** Scheme renaming detection; the rules are in rename-scheme.drl. */
public class Renaming extends de.allerton.analysis.renaming.Renaming
{
  /** Only one type in Scheme.... */
  public int numberOfBlockTypes() { return 1; }

  public Renaming(Difference diff, ParserResult base_parse,
                  ParserResult variant_parse, RenamingStatistics statistics)
  {
    super(diff, base_parse, variant_parse, statistics);
    mapping.setLanguage("scheme");
  }

  public java.net.URL getRuleFile()
  {
    return Renaming.class.getResource("rename-scheme.drl");
  }

  /** Every definition takes part; the rules only care whether it has a
   ** block. */
  protected DefinitionFact createDefinitionFact(Definition def)
  {
    getStatistics().countDefinition();
    return new DefinitionFact(def, null, hasBlock(def));
  }

  public boolean hasBlock(Object o)
  {
    return baseTable.findBlock(((Variable)o).getAtom()) != null;
  }
}
