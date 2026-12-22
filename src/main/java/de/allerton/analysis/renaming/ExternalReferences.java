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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/renaming/ExternalReferences.java.rca $
 * $Revision: 1.10 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:26 2009 $
 * $State: Released $
 */
package de.allerton.analysis.renaming;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import de.allerton.analysis.parser.SymbolTable;

public class ExternalReferences implements Serializable
{
  private HashMap<String, ExternalReference> references;   /* key: baseDef(String)
                                  ** element: ExternalReference */

  public ExternalReferences() { this.references = new HashMap<>(); }

  public void addExternalReference(File baseFile, String baseDef,
                                   File variantFile, String variantDef)
  {
    ExternalReference reference = references.get(baseDef);
    if (reference == null)
      {
        reference = new ExternalReference(baseDef, baseFile, variantFile);
        references.put(baseDef, reference);
      }
    reference.addDefinition(variantDef);
  }

  public void addExternalReference(ExternalReference newReference)
  {
    ExternalReference reference =
      references.get(newReference.getBaseDefinition());
    if (reference == null)
      references.put(newReference.getBaseDefinition(), newReference);
    else
      reference.addReference(newReference);
  }

  public ExternalReference getExternalReference(String baseDefSignature)
  {
    if (baseDefSignature == null) return null;
    //          System.err.println("§§§§ "+baseDefSignature);
    return references.get(baseDefSignature);
  }

  //////////////////////////////////////////////////////////////////////////

  public String toString()
  {
    String erg = "ExternalReferences:\n";
    for (ExternalReference reference : references.values())
      erg += reference+"\n";
    return erg;
  }

  //////////////////////////////////////////////////////////////////////////

  public void save(File file)
  {
    try
      {
        FileOutputStream fstream = new FileOutputStream(file);
        ObjectOutputStream p =
          new ObjectOutputStream(new GZIPOutputStream(fstream));
        for (ExternalReference reference : references.values())
          p.writeObject(reference);
        p.flush();
        p.close();
        fstream.close();
      }
    catch (IOException e)
      {
        System.err.println("Error writing file: "+file.toString());
        e.printStackTrace(System.err);
      }
  }

  public void load(ArrayList<File> files, SymbolTable table)
  {
    int i = 0;
    try
      {
        ExternalReference ref = null;
        for (i = 0; i < files.size(); i++)
          {
            File file = files.get(i);
            // System.err.println("EXTERNALS in "+file);
            FileInputStream fstream = new FileInputStream(file);
            ObjectInputStream p =
              new ObjectInputStream(new GZIPInputStream(fstream));
            try
              {
                while (true)
                  {
                    ref = (ExternalReference)p.readObject();
                    if (table.findSignature(ref.getBaseDefinition()) != null)
                      {
                        addExternalReference(ref);
                        //                          System.err.print(ref);
                      }
                  }
              }
            catch(IOException e) {}
            p.close();
            fstream.close();
          }
      }
    catch (Exception e)
      {
        System.err.println("Error reading file: " +
                           files.get(i).toString());
        e.printStackTrace(System.err);
      }
  }

  /////////////////////////////////////////////////////////////////////

  public class ExternalReference implements Serializable
  {
    private String baseDefinition;
    private File baseFile, variantFile;
        
    private String[] variantDefinitions;
    private int[] timesReferenced;

    private int size;
    private final int increment = 5;
    
    public ExternalReference(String baseDefinition, File baseFile, 
                             File variantFile)
    {
      this.baseDefinition = baseDefinition;
      this.baseFile = baseFile;
      this.variantFile = variantFile;

      variantDefinitions = new String[10];
      timesReferenced = new int[10];
      size = 0;
    }
    
    public final void addDefinition(String variantDefinition)
    {
      addDefinition(variantDefinition, 1);
    }

    public final void addDefinition(String variantDefinition, int times)
    {
      for (int i = 0; i < size; i++)
        if (variantDefinitions[i].equals(variantDefinition))
          {
            timesReferenced[i] += times;
            return;
          }
      ensureCapacity(size + 1);
      variantDefinitions[size] = variantDefinition;
      timesReferenced[size++] = times;
    }
        
    public final void addReference(ExternalReference ref)
    {
      for (int i = 0, l = ref.size; i < l; i++)
        addDefinition(ref.variantDefinitions[i], ref.timesReferenced[i]);
    }

    /////////////////////////////////////////////////////////////////
        
    public String getBaseDefinition() { return baseDefinition; }
    public File getBaseFile() { return baseFile; }
    public File getVariantFile() { return variantFile; }

    public String[] getVariantDefinitions() { return variantDefinitions; }
    public int[] getTimesReferenced() { return timesReferenced; }
    public int size() { return size; }

    public int sumOfReferences()
    {
      int sum = 0;
      for (int i = 0; i < size; i++)
        sum += timesReferenced[i];
      return sum;
    }

    /////////////////////////////////////////////////////////////////
    
    public final void ensureCapacity(int minCapacity)
    {
      int oldCapacity = variantDefinitions.length;
      if (minCapacity > oldCapacity)
        {
          String[] oldStrings = variantDefinitions;
          int[] oldInts = timesReferenced;
          int newCapacity = (oldCapacity + increment);
          if (newCapacity < minCapacity) newCapacity = minCapacity;

          variantDefinitions = new String[newCapacity];
          timesReferenced = new int[newCapacity];
          System.arraycopy(oldStrings, 0, variantDefinitions, 0, oldCapacity);
          System.arraycopy(oldInts, 0, timesReferenced, 0, oldCapacity);
        }
    }

    /////////////////////////////////////////////////////////////////

    public String toString()
    {
      String erg = "  Base: " + baseDefinition + "\n  Variants:\n";
      for (int i = 0; i < size(); i++)
        erg +=
          "    " + variantDefinitions[i] + " [" + timesReferenced[i] + "]\n";
      return erg;
    }
  }
}



