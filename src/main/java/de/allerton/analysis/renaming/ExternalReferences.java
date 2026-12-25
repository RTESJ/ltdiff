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

  /**
   * Adds the references of files to the definitions in table.  A file
   * that cannot be read is reported and skipped; the others still count.
   */
  public void load(ArrayList<File> files, SymbolTable table)
  {
    for (File file : files)
      {
        // System.err.println("EXTERNALS in "+file);
        try (ObjectInputStream p = new ObjectInputStream(
               new GZIPInputStream(new FileInputStream(file))))
          {
            while (true)
              {
                ExternalReference ref = (ExternalReference)p.readObject();
                if (table.findSignature(ref.getBaseDefinition()) != null)
                  addExternalReference(ref);
              }
          }
        catch (java.io.EOFException e) {}   // read them all
        catch (Exception e)
          {
            System.err.println("Error reading file: " + file);
            e.printStackTrace(System.err);
          }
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
