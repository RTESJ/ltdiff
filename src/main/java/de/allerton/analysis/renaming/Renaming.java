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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.drools.model.codegen.ExecutableModelProject;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.runtime.KieSession;

import de.allerton.analysis.parser.Block;
import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.Reference;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;

public abstract class Renaming
{
  public SymbolTable baseTable, variantTable;
  //public TokenAST baseTree, variantTree;
  public Atom[] baseAtomList, variantAtomList;
  public TokenMapper mapper;
  /** The rule session; only set while {@link #find} runs. */
  protected KieSession session;
  protected Mapping mapping;
  protected ExternalReferences xRefs;
  private Blocks[] variantBlocks;
  /** Comparisons already inserted: Jess silently dropped duplicate facts. */
  private Set<Comparison> comparisons;
  /** The counts of the work, which the caller passes in. */
  private final RenamingStatistics statistics;

  /** Compiled rules, keyed by rule file URL; compiling DRL is expensive. */
  private static final Map<String, KieBase> KIE_BASES = new HashMap<>();

  /** The package a rule file declares. */
  private static final java.util.regex.Pattern RULE_PACKAGE =
    java.util.regex.Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)");

  private HashMap<Definition, HashMap<Definition, ArrayList<Pair>>>
    referenceMapping;                   // key: definition FROM
                                      // value: another map:
                                         // key: definition TO
                                         // value: Pair ArrayList

  protected abstract int numberOfBlockTypes();

  private Renaming() { statistics = null; /* illegal */ }

  public Renaming(Difference diff, ParserResult base_parse,
                  ParserResult variant_parse, RenamingStatistics statistics)
  {
    // System.err.println("renaming...");
    this.statistics = statistics;

    mapper = new TokenMapper(diff);
    baseTable = base_parse.getTable();
    variantTable = variant_parse.getTable();
    mapping = new Mapping(baseTable, variantTable);
    //baseTree = base_parse.getTree();
    //variantTree = variant_parse.getTree();
    baseAtomList = base_parse.getChunks().getAtoms();
    variantAtomList = variant_parse.getChunks().getAtoms();
  }

  /** The counts of this renaming's work. */
  public RenamingStatistics getStatistics() { return statistics; }

  /** The Drools rule file (DRL) for this language. */
  public abstract java.net.URL getRuleFile();

  /**
   * Creates the rule fact for a base definition, or returns null if the
   * language's rules should ignore it.
   */
  protected abstract DefinitionFact createDefinitionFact(Definition def);

  public Mapping find(ArrayList<File> xRefFiles)
  {
    initBlocks();
    loadXRefs(xRefFiles);
    referenceMapping = new HashMap<>();
    comparisons = new HashSet<>();
    java.net.URL url = getRuleFile();
    if (url == null)
      System.err.println("  renaming rules for " + mapping.getLanguage() +
                         " not found!");
    else
      {
        try
          {
            session = kieBaseFor(url).newKieSession();
            session.setGlobal("renaming", this);
            for (Definition def : baseTable.getDefinitions().values())
              {
                DefinitionFact fact = createDefinitionFact(def);
                if (fact != null)
                  {
                    session.insert(fact);
                    putInMapping(def);
                  }
              }
            session.fireAllRules();
          }
        catch (RuntimeException e)
          {
            e.printStackTrace();
          }
        finally
          {
            if (session != null) session.dispose();
            session = null;
          }
      }
    referenceMapping = null;
    comparisons = null;
    return mapping;
  }

  private static synchronized KieBase kieBaseFor(java.net.URL ruleFile)
  {
    String key = ruleFile.toExternalForm();
    KieBase base = KIE_BASES.get(key);
    if (base == null)
      {
        base = buildKieBase(ruleFile);
        KIE_BASES.put(key, base);
      }
    return base;
  }

  private static KieBase buildKieBase(java.net.URL ruleFile)
  {
    KieServices services = KieServices.Factory.get();
    String path = ruleFile.getPath();
    String file = path.substring(path.lastIndexOf('/') + 1);
    KieFileSystem kfs = services.newKieFileSystem();
    // Each rule file gets its own module, so languages do not overwrite
    // each other in the KIE repository.
    kfs.generateAndWritePomXML(services.newReleaseId(
      "de.allerton.analysis", "renaming-" + file.replaceAll("\\W", "-"),
      "1.0.0"));
    try (java.io.InputStream in = ruleFile.openStream())
      {
        byte[] rules = in.readAllBytes();
        // Drools expects a rule file in the folder of the package it declares.
        java.util.regex.Matcher pkg = RULE_PACKAGE.matcher(
          new String(rules, java.nio.charset.StandardCharsets.UTF_8));
        String folder = pkg.find() ? pkg.group(1).replace('.', '/') + "/" : "";
        kfs.write("src/main/resources/" + folder + file, rules);
      }
    catch (java.io.IOException e)
      {
        throw new java.io.UncheckedIOException("Cannot read " + ruleFile, e);
      }
    KieBuilder builder =
      services.newKieBuilder(kfs).buildAll(ExecutableModelProject.class);
    Results results = builder.getResults();
    if (results.hasMessages(Message.Level.ERROR))
      throw new IllegalStateException("Errors in " + ruleFile + ":\n" +
                                      results.getMessages(Message.Level.ERROR));
    return services.newKieContainer(builder.getKieModule().getReleaseId())
      .getKieBase();
  }

  protected void initBlocks()
  {
    int types = numberOfBlockTypes();

    variantBlocks = new Blocks[types];
    for (int i = 0; i < types; i++)
      variantBlocks[i] = new Blocks();
    // variant...
    for (Block b : variantTable.blocks())
      variantBlocks[b.getType()].addBlock(b);
  }

  protected void loadXRefs(ArrayList<File> xRefFiles)
  {
    xRefs = new ExternalReferences();
    if (xRefFiles != null)
      xRefs.load(xRefFiles, baseTable);
    //          System.err.println(xRefs);
  }

  public void putInMapping(Definition from) { mapping.addMapping(from); }

  public void putInMapping(Definition from, Definition to)
  {
    mapping.addMapping(from, to);
    if (!from.getName().equals(to.getName()))
      System.err.println(from + " => " + to);

    HashMap<Definition, ArrayList<Pair>> fromTable = referenceMapping.get(from);
    if (fromTable != null)
      {
        ArrayList<Pair> pairs = fromTable.get(to);
        if (pairs != null)
          for (Pair pair : pairs)
            mapping.addMapping(pair.from, pair.to);
      }
  }

  /** This method tries to find something like this:<br>
   ** <pre>base:         variant:
   **
   **    a ------------ a
   **    x1             y1
   **    ...            ...
   **    xn             yn
   **    b ------------ b
   ** </pre>
   ** where a,b,x,y are Token, x ist the parameter and y the result.
   ** The changed tokens x1..xn between the nearest unchanged tokens a and
   ** b map to y1..yn, if every xi has the type of yi: a renaming changes
   ** the text of tokens, not their kinds.  Usually n is 1, but changed
   ** tokens can be adjacent, such as both uses of a renamed variable in
   ** Scheme's (* r r).
   **/
  public Atom[] findInVariant(Atom baseAtom)
  {
    // A name has no chunk when a syntax error left it out of the tree.
    if (baseAtom == null || baseAtom.getOwner() == null) return null;
    int baseIndex = baseAtom.getOwner().getIndex();
    if (baseIndex < 0 || baseIndex >= mapper.size()) return null;
    // The nearest unchanged neighbours; without both, nothing to match on.
    int before = baseIndex - 1;
    while (before >= 0 && mapper.mapToVariants(before).length == 0) before--;
    int after = baseIndex + 1;
    while (after < mapper.size() && mapper.mapToVariants(after).length == 0)
      after++;
    if (before < 0 || after >= mapper.size()) return null;
    int variantBefore = mapper.mapToVariants(before)[0].getIndex();
    int variantAfter = mapper.mapToVariants(after)[0].getIndex();
    if (variantAfter - variantBefore != after - before) return null;
    for (int i = 1; i < after - before; i++)
      if (variantAtomList[variantBefore + i].getType() !=
          baseAtomList[before + i].getType())
        return null;

    Atom[] resultA = new Atom[1];
    resultA[0] = variantAtomList[variantBefore + (baseIndex - before)];
    return resultA;
  }

  // *****************
  // This is the former version of findInVariant
  // It is more complicated since by then every token in the base was
  // matched with several tokens in the variant.
  // *****************

//    public Atom[] findInVariant(Atom baseAtom)
//    {
//      ArrayList collection = new ArrayList<>();
//      int upIndex = -1;

//      //      if (baseAtom.getOwner() == null) {
//      //          System.err.println("No Owner: "+baseAtom);
//      //          return null;
//      //      }
//      int baseIndex = baseAtom.getOwner().getIndex();
//      ChunkList.Chunk[] chunksA = mapper.mapToVariants(baseIndex-1);
//      ChunkList.Chunk[] chunksB = mapper.mapToVariants(baseIndex+1);
//      for (int i = 0; i < chunksA.length; i++)
//        for (int j = 0; j < chunksB.length; j++)
//      {
//        if (chunksB[j].getIndex() - chunksA[i].getIndex() == 2 &&
//            variantAtomList[chunksA[i].getIndex() + 1].getType() ==
//            baseAtom.getType())
//          {
//            if (i == mapper.upBlockIndex(baseIndex - 1) &&
//                j == mapper.upBlockIndex(baseIndex + 1))
//              upIndex = collection.size();
//            collection.add(variantAtomList[chunksA[i].getIndex()+1]);
//          }
//      }
//      if (collection.size() == 0) return null;
//      Atom[] result = new Atom[collection.size() + (upIndex == -1 ? 1 : 0)];
//      result[0] = (Atom)(upIndex == -1 ? null :
//                     collection.get(upIndex));
//      for (int i = 0, pos = 1, length = collection.size(); i < length; i++)
//        if (i != upIndex)
//      result[pos++] = (Atom)collection.get(i);
//      return result;
//    }

  /** Called from the rules (via the compare methods) while they fire. */
  protected void assertComparison(String type, Definition name,
                                  Definition similarTo, int similarity,
                                  int relevance)
  {
    if (similarity == 0 || relevance == 0) return;  // ????
    //  if (similarTo == null) {
    //    System.err.println(" %%% "+name+" %%% "+similarTo+" %%% "+type);
    //  }
    Comparison c =
      new Comparison(type, name, similarTo, similarity, relevance);
    if (comparisons.add(c))
      session.insert(c);
    statistics.countComparison();
  }

  public void compareDefinition(Definition def)
  {
    try
      {
        //System.err.println("### " + def);
        Atom[] variantAtom = findInVariant(def.getAtom());
        if (variantAtom == null) return;
        for (int i = 0; i < variantAtom.length; i++)
          {
          if (variantAtom[i] != null)
            {
              Definition variantDef =
                variantTable.findDefinition(variantAtom[i]);
              if (variantDef != null)
                assertComparison(Comparison.DEFINITION, def, variantDef,
                                 (i == 0 ? 100 : 80), 1);
            }
        }
      }
    catch(Throwable e) { e.printStackTrace(System.err); }
  }

  public void compareReferences(Definition def)
  {
    ArrayList<Reference> references = def.getReferences();
    // System.err.println("### " + def.getSignature());
    // System.err.println("  # " + references);
    HashMap<Definition, ArrayList<Object>> definitions = new HashMap<>();
    // key: similarTo  element: the pairs of references, and the signatures
    // of the external references
    if (references != null && references.size() > 0)
      {
        Definition[] defs = new Definition[10];
        for (int i = 0, size = references.size(); i < size; i++)
          {
            Reference fromRef = references.get(i);
            Atom[] atom = findInVariant(fromRef.getAtom());
            if (atom == null) continue;

            defs = (atom.length > defs.length ?
                    new Definition[atom.length] : defs);
          inner:
            for (int j = 0; j < atom.length; j++)
              {
                defs[j] = null;
                if (atom[j] == null)
                  continue inner;
                Reference ref = (Reference)variantTable.lookupRef(atom[j]);
                /* System.err.println("### " + j + ": " +
                                   ((Reference)references.
                                    elementAt(i)).getAtom() +
                                    " -> " + atom[j]); */
                if (ref != null && (defs[j] = ref.getDefinition()) != null)
                  {
                    // System.err.print("  continue(skip)?  ");
                    for (int k = 0; k < j; k++)
                      if (defs[j] == defs[k])
                        {
                          // System.err.println("yes!");
                          continue inner;
                        }
                    // System.err.println("no!");
                    Pair pair;
                    ArrayList<Object> tmp = definitions.get(defs[j]);
                    if (tmp == null)
                      definitions.put(defs[j], tmp = new ArrayList<>());
                    tmp.add(pair = new Pair(fromRef, ref));

                    HashMap<Definition, ArrayList<Pair>> fromTable =
                      referenceMapping.get(def);
                    if (fromTable == null)
                      referenceMapping.put(def, fromTable = new HashMap<>());
                    ArrayList<Pair> pairs = fromTable.get(defs[j]);
                    if (pairs == null)
                      fromTable.put(defs[j], pairs = new ArrayList<>());
                    pairs.add(pair);
                  }
              }
          }
      }
    // the external references
    ExternalReferences.ExternalReference ref =
      xRefs.getExternalReference(def.getSignature());
    //  System.err.print(ref);
    if (ref != null) {
      String[] signatures = ref.getVariantDefinitions();
      int[] times = ref.getTimesReferenced();
      for (int i = 0, s = ref.size(); i < s; i++)
        {
          Definition variant =
            (Definition)variantTable.findSignature(signatures[i]);
          if (variant == null) continue; // def. from other file
          ArrayList<Object> tmp;
          if (!definitions.containsKey(variant))
            definitions.put(variant, tmp = new ArrayList<>());
          else
            tmp = definitions.get(variant);
          for (int j = 0; j < times[i]; j++)
            tmp.add(signatures[i]);
        }
    }

    for (Map.Entry<Definition, ArrayList<Object>> entry :
           definitions.entrySet())
      {
        Definition similarTo = entry.getKey();
        ArrayList<Object> foundReferences = entry.getValue();
        if (foundReferences != null)
          {
            int size = ((references == null ? 0 : references.size()) +
                        (ref == null ? 0 : ref.sumOfReferences()));
            assertComparison(Comparison.REFERENCES, def, similarTo,
                             (foundReferences.size() * 100) / size, size);
          }
      }
  }

  public ExternalReferences calculateExternalReferences()
  {
    ArrayList<Definition> externalDefs = baseTable.getExternalDefinitions();
    ExternalReferences references =
      new ExternalReferences(/*baseTable.getFile()*/);

    for (int i = 0, l = externalDefs.size(); i < l; i++)
      {
        Definition definition = externalDefs.get(i);

        ArrayList<Reference> refs = definition.getReferences();
        //System.err.println("### "+definition+"  ### "+refs);
        if (refs != null && refs.size() > 0)
          {
            for (int j = 0, size = refs.size(); j < size; j++)
              {
                Atom[] atom =
                  findInVariant(refs.get(j).getAtom());
                if (atom == null) continue;
                HashSet<Definition> defs = new HashSet<>();

              inner:
                for (int k=0; k<atom.length; k++)
                  {
                    if (atom[k] == null) continue inner;
                    Reference ref = (Reference)variantTable.lookupRef(atom[k]);
                    Definition variantDefinition;
                    if (ref != null &&
                        (variantDefinition = ref.getDefinition()) != null)
                      {
                        //System.err.print("  continue(skip)?  ");
                        if (!defs.add(variantDefinition))
                          {
                            // System.err.println("yes!");
                            continue inner;
                          }
                        // System.err.println("no!");
                        String baseSignature = definition.getSignature();
                        String variantSignature =
                          variantDefinition.getSignature();
                        //System.err.println(baseSignature+" - "+variantSignature);
                        if (baseSignature != null && variantSignature != null)
                          references.
                            addExternalReference(baseTable.getFile(),
                                                 baseSignature,
                                                 variantTable.getFile(),
                                                 variantSignature);
                      }
                  }
              }
          }
      }
    return references;
  }

  public void compareBlock(Definition def)
  {
    try
      {
        //System.err.println("### "+def);
        int type = 1;
        Block baseBlock = baseTable.findBlock(def.getAtom());
        if (baseBlock == null) return;
        type = baseBlock.getType();
        //System.err.println("### "+baseBlock);

        int[] blockIndex = new int[variantBlocks[type].size()];
        boolean[] blockSeen = new boolean[variantBlocks[type].size()];
        int[] refs = new int[10];
        for (int i = baseBlock.getBegin(), end = baseBlock.getEnd();
             i <= end; i++)
          {
            ChunkList.Chunk[] chunks = mapper.mapToVariants(i);
            refs = (chunks.length > refs.length ?
                    new int[chunks.length] : refs);
            //System.err.print("{");
            for (int j = (blockSeen.length - 1); j >= 0; j--)
              blockSeen[j] = false;
            for (int j = 0; j < chunks.length; j++)
              {
                int variantIndex = chunks[j].getIndex();
                int k = variantBlocks[type].find(variantIndex);
                if (k != -1)
                  {
                    //System.err.print("(");
                    if (blockSeen[k])
                      {
                        //System.err.print("["+k+"] ");
                        continue;
                      }
                    blockSeen[k] = true;
                    //System.err.print(k+" ");
                    blockIndex[k]++;

                    Block block = variantBlocks[type].getBlockAt(k);
                  inner:
                    while (block.getParent() != null)
                      {
                        block = block.getParent();
                        k = variantBlocks[type].find(block.getBegin());
                        if (k != -1)
                          {
                            if (blockSeen[k])
                              {
                                //System.err.print("["+k+"] ");
                                continue inner;
                              }
                            blockSeen[k] = true;
                            //System.err.print(k+" ");
                            blockIndex[k]++;
                          }
                        else
                          {
                            System.err.println("OOPS! Problem in "+
                                               "Renaming! " + block+"\n" +
                                               variantBlocks[type]);
                          }
                      }
                    //System.err.print(")");
                  }
                // else System.err.print("- ");
              }
            //System.err.print("} ");
          }

        //System.err.println();
        Block b;
        for (int j=0, l=blockIndex.length; j < l; j++)
          if (blockIndex[j] > 0)
            {
              b = variantBlocks[type].getBlockAt(j);
              assertComparison(Comparison.BLOCK, def, b.getDefinition(),
                               (blockIndex[j]*200 /
                                (baseBlock.getLength() + b.getLength())),
                               baseBlock.getLength());
            }
      }
    catch (Exception e)
      {
        System.err.println(def);
        e.printStackTrace(System.err);
      }
  }

  public boolean equalNames(Definition d1, Definition d2)
  {
    return (d1.getName().equals(d2.getName()));
  }

  private class Pair
  {
    Reference from, to;

    public Pair(Reference from, Reference to)
    {
      this.from = from;
      this.to = to;
    }

    public String toString()
    {
      return "#(Pair " + from.getAtom() + " " + to.getAtom() + ")";
    }
  }
}
