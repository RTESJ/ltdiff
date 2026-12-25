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

package de.allerton.analysis.parser.java.symtab;

import static de.allerton.analysis.parser.java.lexer.JavaLexer.CHAR_LITERAL;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.DEC;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.DOT;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.IDENT;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INC;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_ADD_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_AND_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_ANNOTATION;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_ASSIGNMENT_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_CAST_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_COMMENT;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_COND_TEST_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_CONSTANT;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_EQUAL_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_EXCL_OR_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_EXPRESSION;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_INCL_OR_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_INSTANCE_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_LAMBDA;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_LOGICAL_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_METHOD_REF;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_MULT_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_NAME;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_NEW_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_PARAMETER_LIST;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_PATTERN;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_POSTFIX_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_PRIMARY_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_REL_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_SHIFT_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_SWITCH_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_TYPE;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_TYPE_ARGUMENTS;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_UNARY_EXPR;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LBRACK;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_boolean;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_byte;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_char;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_class;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_double;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_false;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_float;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_int;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_long;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_null;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_short;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_super;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_this;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LITERAL_true;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.LPAREN;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.NUM_FLOAT;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.NUM_INT;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.RBRACK;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.RPAREN;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.STRING_LITERAL;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import de.allerton.analysis.parser.Token;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.VersionEntry;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.suffix.Atom;

public class SymbolTable
  extends de.allerton.analysis.parser.SymbolTable
  implements Constants, Serializable
{
  /** The package that contains the class that is currently beeing parsed.
   ** This is the root of the scope hierarchie. */
  private PackageDef pkg;

  /** The "scopes" stack is used during parsing and resolving. On the top is
   ** always the scope that is beeing processed. The "baseScope" is on the
   ** bottom. */
  private ArrayDeque<ScopeDef> scopes;

  /** This variable is changed in pushScope and popScope and used by the
   ** all lookup algorithms. It is set to true, when the method that was
   ** pushed last, is declared static. */
  private boolean static_context;

  /** Since the "scopes" stack is used for qualified lookup as well, this
   ** stack is maintained by the traversion routines and used by the
   ** visibility check routine (accessible) */
  private ArrayDeque<Definition> callContext;

  /** This ArrayDeque is used by methodLookup and variableLookup to hold the
   ** classes that are looked at when searching the inheritance hierarchy. */
  private ArrayDeque<ScopeDef> lookupScope;

  /** This hashtable contains classes that have been explicitly imported. */
  private HashMap<String, Object> importedClasses_tmp;  // only for temporary use!

  /** This hashtable contains packages that have been imported using the
   ** "imports package.*;"  statement */
  private HashMap<String, PackageDef> importedPackages_tmp; // only for temporary use!

  /** The class/interface that is currently beeing parsed. */
  private HasImports currentUnit;

  /** The type parameters of the generic declaration whose header is being
   ** parsed, and the references in that header, or null.  The class or
   ** method they belong to does not exist until its header is complete;
   ** they are put in its scope as soon as it does. */
  private ArrayList<TypeParameterDef> pendingTypeParameters;
  private ArrayList<Object> pendingReferences;


  /** All classes that are already known to the symboltable are stored in
   ** this variable. These are the parsed classes/interfaces as well as the
   ** ones created by reflection. */
  private HashMap<String, HasImports> loadedClasses;

  /** The scope that is the root of the scope hierarchy */
  private ScopeDef baseScope;

  /** The last class the String operators in baseScope were declared for. */
  private HasImports stringType;

  /** References to the primitive types are stored in public fields to enable
   ** easy and quick access. */
  PrimitiveDef pBoolean,pDouble,pFloat,pLong,pInt,
    pShort,pByte,pChar,pVoid;

  /** These two classes are used as wildcards when resolving methods. */
  DummyClass anyType, anyObjectType;

  /** This flag is used while saving the definitions to determine what is to
   ** be saved. */
  boolean saveSummary = false;

  /** The keys of this hashtable are the components of the "ArrayDef"s */
  private HashMap<HasImports, ArrayDef> arrays = new HashMap<>();

  /** The treewalker */
  private ExpressionWalker walker;

  public SymbolTable(File file, VersionSet versionSet)
  {
    setVersionSet(versionSet);
    setFile(file);

    importedPackages_tmp = new HashMap<>();
    importedClasses_tmp = new HashMap<>();
    loadedClasses = new HashMap<>();
    scopes = new ArrayDeque<>();
    pkg = null;
    lookupScope = new ArrayDeque<>();
    callContext = new ArrayDeque<>();
    static_context = false;
    currentUnit = null;

    importedPackages_tmp.put("java.lang", HasImports.javaLang);
    DummyClass jlObject = (DummyClass)loadClass("java.lang.Object");

    baseScope = new BlockDef("~BaseScope~", null, null, null);
    pushScope(baseScope);
    baseScope.setDorBScope(true);

    init();

    walker = new ExpressionWalker(this);
  }

  public void addToLoadedClasses(HasImports cl)
  {
    loadedClasses.put(cl.getQualifiedName(),cl);
    addStringOperators(cl);
  }

  /**
   * Declares the String operators for cl, if it is a java.lang.String
   * they do not know yet.  Parsing or summarizing the JDK's String.java
   * replaces the String loaded by reflection, and string literals then
   * have the new class as their type.
   */
  private void addStringOperators(HasImports cl)
  {
    if (anyType == null || cl == stringType ||
        !"java.lang.String".equals(cl.getQualifiedName()))
      {
        return;
      }

    stringType = cl;
    addBinop("+", cl, cl, cl);
    addBinop("+", cl, anyType, cl);
    addBinop("+", anyType, cl, cl);
  }

  public void setVersionSet(VersionSet v)
  {
    super.setVersionSet(v);
    if (v != null) findClassesInSummaries(v);
  }

  //////////////////////////////////////////////////////////////////////////
  // Creating a Reference //////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  protected de.allerton.analysis.parser.Reference createReference(Atom tok)
  {
    return new Reference(tok, this);
  }

  //////////////////////////////////////////////////////////////////////////
  // Creating Arrays ///////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

    /** The function returns an ArrayDef with a component of the type "type".
     */
  public ArrayDef getArrayOf(HasImports type)
  {
    ArrayDef array = arrays.get(type);
    if (array == null)
      {
        array = new ArrayDef(type, this);
        arrays.put(type, array);
      }
    return array;
  }

  /** This function returns a multidimensional Array of a certain type or
     ** -if dimensions==0- the type itself. */
  public HasImports getArrayOf(HasImports type, int dimensions)
  {
    for (int i=0; i<dimensions; i++) { type = getArrayOf(type); }
    return type;
  }

  ///////////////////////////////////////////////////////////////////////////
  // the following methods are used by the parser to build up the table /////
  ///////////////////////////////////////////////////////////////////////////

    /** If no "package" statement was used, this routine creates a default
     ** package and pushes it onto the stack. */
  private void ensurePackage()
  {
    if (pkg == null)
      {   // the default package must be created
        pkg = new PackageDef("", currentScope(), null, this);
        pkg.setDorBScope(true);
        currentScope().add(pkg);
        pushScope(pkg);
      }
  }

  public void definePackage(Reference ref)
  {
    if (pkg != null)
      {
        throw new RuntimeException("Oops! Another package definition?");
      }

    while (ref != null)
      {
        ref.setPureReference(true);
        pkg = new PackageDef(ref.getName(), currentScope(),
                             ref.getAtom(), this);
        currentScope().add(pkg);
        pushScope(pkg);
        saveDefinition(ref.getAtom(), pkg);
        ref = ref.getNextScope();
      }
  }

  public void defineClass(Atom atom, Reference superClass,
                          Object[] interfaces, Modifiers mods)
  {
    ensurePackage();
    ClassDef cl = new ClassDef(atom!=null ? atom.getText() : "~anonClass~",
                               currentScope(), atom, this, mods);
    //for (Reference tmp=superClass; tmp!=null; tmp=tmp.getNextScope())
    //  tmp.setPureReference(true);
    cl.setSuperClass(superClass);
    //for (int i=0; i<interfaces.length; i++)
    //  for (Reference tmp=(Reference)interfaces[i]; tmp!=null;
    //   tmp=tmp.getNextScope())
    //tmp.setPureReference(true);
    cl.setSuperInterfaces(interfaces);
    currentScope().add(cl);
    pushScope(cl);
    adoptTypeParameters();
    addToLoadedClasses(cl);
    if (atom != null) { saveDefinition(atom, cl); }
    currentUnit = cl;
    currentUnit.importedPackages = importedPackages_tmp;
    currentUnit.importedClasses = importedClasses_tmp;
  }

  public void defineInterface(Atom atom, Object[] ext, Modifiers mods)
  {
    ensurePackage();
    InterfaceDef cl = new InterfaceDef(atom.getText(),currentScope(),
                                       atom, this, mods);
    //for (int i = 0; i < ext.length; i++)
    //for (Reference tmp=(Reference)ext[i]; tmp != null;
    //   tmp=tmp.getNextScope())
    //tmp.setPureReference(true);
    cl.setSuperInterfaces(ext);
    currentScope().add(cl);
    pushScope(cl);
    adoptTypeParameters();
    addToLoadedClasses(cl);
    saveDefinition(atom, cl);
    currentUnit = cl;
    currentUnit.importedPackages = importedPackages_tmp;
    currentUnit.importedClasses = importedClasses_tmp;
  }

  public void addImport(Reference ref)
  {
    ensurePackage();
    // make it a pure reference:
    for (Reference tmp = ref; tmp != null; tmp = tmp.getNextScope())
      {
        tmp.setPureReference(true);
      }
    String text = ref.getText();
    if (ref.getLastScope().getText().equals("*"))
      {
        text = text.substring(0,text.length() - 2);
        PackageDef p = (PackageDef)importedPackages_tmp.get(text);
        if (p == null)
          {
            PackageDef curr = null;
            for (Reference tmp = ref;
                 (tmp != null && !tmp.getText().equals("*"));
                 tmp = tmp.getNextScope())
              {
                p = new PackageDef(tmp.getName(), p, tmp.getAtom(), this);
                if (curr != null) curr.add(p);
                curr = p;
              }
            importedPackages_tmp.put(text,curr);
            // System.err.println("  IMPORT: " + curr.getQualifiedName() +
            //                    " (Package)");
          }
      }
    else
      {
        String className = ref.getLastScope().getText();
        importedClasses_tmp.put(className, ref.getText());
        // System.err.println("  IMPORT: "+ref.getText()+" (Class)");
        //HasImports cl = loadClass(ref.getText());
        //if (cl!=null)
        //        importedClasses_tmp.put(className,cl);
      }

    // ist der klassenname drin?
    // ist der packagename drin
    //                 -> macht es ohne ueberhaupt sinn? NICHT BEACHTET
    // ist ein ".*" am ende?
  }

  public void defineMethod(Atom name, Reference type, Object[] param,
                           Object[] except, Modifiers mods)
  {
    if (currentScope() instanceof InterfaceDef)
      mods.setModifier(MOD_PUBLIC); // members of interf.are implicitly public
    MethodDef meth =
      new MethodDef((name != null ? name.getText() : "~unnamed~"),
                    currentScope(), name, this, mods);
    meth.setParameters(param);
    meth.setExceptions(except);
    meth.setType(type);
    //if (type != null) { type.setPureReference(true); }

    currentScope().add(meth);
    pushScope(meth);
    adoptTypeParameters();
    if (name != null) saveDefinition(name, meth);
  }

  /** Starts the type parameters of a generic declaration. */
  public void beginTypeParameters()
  {
    adoptTypeParameters();  // of a declaration that was never completed
    pendingTypeParameters = new ArrayList<>();
    pendingReferences = new ArrayList<>();
  }

  /** Defines a type parameter with the References to its bounds. */
  public void defineTypeParameter(Atom atom, Object[] bounds)
  {
    TypeParameterDef def = new TypeParameterDef(atom, bounds, this);
    if (pendingTypeParameters != null) { pendingTypeParameters.add(def); }
    saveDefinition(atom, def);
  }

  /** Defines the accessor methods of the components of the record whose
   ** scope is current, but those that it declares itself.  Its components
   ** are its fields that are not static, since it has no others. */
  public void defineAccessors()
  {
    ScopeDef record = currentScope();
    ArrayList<VariableDef> components = new ArrayList<>();
    for (Definition def : record.getChildren().values())
      {
        ArrayList<Definition> defs = (def instanceof MultiDef ?
                                      ((MultiDef)def).getDefs() :
                                      new ArrayList<>(List.of(def)));
        VariableDef component = null;
        boolean declared = false;
        for (Definition one : defs)
          {
            if (one instanceof VariableDef &&
                ((VariableDef)one).getModifiers() != null &&
                !((VariableDef)one).getModifiers().isStatic())
              component = (VariableDef)one;
            Object[] parameters;
            if (one instanceof MethodDef &&
                ((parameters = ((MethodDef)one).getParameters(this)) == null ||
                 parameters.length == 0))
              {
                declared = true;
              }
          }
        if (component != null && !declared) { components.add(component); }
      }
    for (VariableDef component : components)
      {
        record.add(new AccessorDef(component, this));
      }
  }

  /** Puts the type parameters being parsed, and the references in the
   ** header of their declaration, in the current scope. */
  private void adoptTypeParameters()
  {
    if (pendingTypeParameters == null) return;
    ScopeDef scope = currentScope();
    if (scope != null)
      {
        for (TypeParameterDef def : pendingTypeParameters) { scope.add(def); }
        for (Object ref : pendingReferences) { scope.addUnresolved(ref); }
        if (scope instanceof HasImports)
          {
            ((HasImports)scope).setTypeParameters(pendingTypeParameters);
          }
      }
    pendingTypeParameters = null;
    pendingReferences = null;
  }

  public void defineCatch(Atom cat, Definition param)
  {
    MethodDef meth = new MethodDef("~catch~",currentScope(), null,
                                   this, new Modifiers());
    Definition[] params = new Definition[1];
    params[0] = param;
    meth.setParameters(params);
    currentScope().add(meth);
    pushScope(meth);
    //saveDefinition(cat, meth);
  }

  public void defineBlock(Atom atom)
  {
    BlockDef def = new BlockDef("~unnamedBlock~", currentScope(),
                                atom, this);
    currentScope().add(def);
    pushScope(def);
  }

  public void defineVariable(Atom atom, Reference type,
                             Modifiers mods)
  {
    if (currentScope() instanceof InterfaceDef)
      mods.setModifier(MOD_PUBLIC); // members of interf.are impl. public
    VariableDef var = new VariableDef(atom.getText(), currentScope(),
                                      atom, this, mods);
    var.setType(type);
    //if (type != null) { type.setPureReference(true); }

    currentScope().add(var);
    saveDefinition(atom, var);
  }

  public Definition defineParameter(Atom atom, Reference type,
                                    boolean isFinal)
  {
    if (atom == null) { return null; }
    else
      {
        VariableDef par =
          new VariableDef(atom.getText(), null, atom, this,
                          (isFinal? new Modifiers(MOD_FINAL) : null));
        par.setType(type);
        // type.setPureReference(true);

        // the difference to variables is: parameters are not automatically
        // added to the current scope. this will be done later, when the
        // method is defined.
        saveDefinition(atom, par);
        return par;
      }
  }

  public void defineLabel(Atom atom)
  {
    LabelDef label = new LabelDef(atom.getText(), currentScope(),
                                  atom, this);
    currentScope().add(label);
    saveDefinition(atom, label);
  }

  public void reference(TokenAST ref)
  {
    if (pendingReferences != null) pendingReferences.add(ref);
    else if (currentScope() != null) currentScope().addUnresolved(ref);
  }

  public void reference(Reference ref)
  {
    currentScope().addUnresolved(ref);
  }

  ///////////////////////////////////////////////////////////////////////////
  ///////////////////////////////////////////////////////////////////////////
  ///////////////////////////////////////////////////////////////////////////

  Definition pushScope(Definition scope)
  {
    if (!(scope instanceof ScopeDef))
      {
        throw new RuntimeException("Not a ScopeDef was pushed!");
      }
    if (scope instanceof MethodDef &&
        ((MethodDef)scope).getModifiers().isStatic())
      {
        static_context = true;
      }
    scopes.push((ScopeDef)scope);
    return scope;
  }

  public void popScope()
  {
    ScopeDef scope = scopes.pop();
    if (scope instanceof MethodDef &&
        ((MethodDef)scope).getModifiers().isStatic())
      {
        static_context = false;
      }
  }

  public ScopeDef currentScope()
  {
    return (scopes.isEmpty() ? null : scopes.peek());
  }

  ///////////////////////////////////////////////////////////////////////////
  // the following methods are used for resolving (top level) ///////////////
  ///////////////////////////////////////////////////////////////////////////

  public void resolve()
  {
    adoptTypeParameters();  // of a declaration that was never completed
    saveSummary();
    //printFullScope(pkg,false," ");
    //System.err.println("+++++++++++ resolving types... +++++++++++++");

    resolveTypes(pkg);

    //printFullScope(pkg,false," ");
    //System.err.println("+++++++++ resolving references... ++++++++++");

    resolveReferences(pkg);

    //System.err.println("+++++++++++++ ..finished.. +++++++++++++++");
    //printFullScope(pkg,false);
    //reportReferences();
    //System.err.println("+++++++++++++ ..the tree.. +++++++++++++++");
    //File file;
    //save(file = new File("test.tab"));
    //load(file);
    //System.err.println("+++++++++++++ neu geladen: +++++++++++++++");
    //printFullScope(pkg,false);
  }

  public void saveSummary()
  {
    //Check, if we are able to create a summary file:
    //          System.err.println(getFile());
    //          System.err.println(getVersionSet());
    VersionEntry version;
    if (getVersionSet() != null &&
        (version = getVersionSet().getEntry(getFile())) != null)
      {
        save(version.getSummary());
      }
    else
      {
        System.err.println("File is not in VersionSet: " + getFile() +"!");
      }
  }

  private void save(File file)
  {
    try
      {
        saveSummary = true;
        FileOutputStream fstream = new FileOutputStream(file);
        ObjectOutputStream p =
          new ObjectOutputStream(new GZIPOutputStream(fstream));
        String[] classes = getVisibleClasses();
        p.writeObject(classes);

        ScopeDef tmp = pkg;
        while (tmp != null &&
               tmp.getParentScope() != null &&
               !tmp.getParentScope().getDorBScope())
          {
            tmp = tmp.getParentScope();
          }
        p.writeObject(tmp);
        p.flush();
        p.close();
        fstream.close();
      }
    catch (IOException e)
      {
        System.err.println("Error writing file: "+file.toString());
        System.err.println(e.toString());
        e.printStackTrace(System.err);
      }
    finally { saveSummary = false; }
  }

  private String[] getVisibleClasses()
  {
    ArrayList<String> classes = new ArrayList<>();
    for (de.allerton.analysis.parser.Definition d : getDefinitions().values())
      {
        Definition def = (Definition)d;
        if (def instanceof HasImports && !(def instanceof TypeParameterDef) &&
            def.getSignature() != null)
          {
            classes.add(def.getQualifiedName());
            //System.err.println("visible: "+def.getQualifiedName());
          }
      }
    return classes.toArray(new String[classes.size()]);
  }

  private Definition load(File file)
  {
    Definition erg = null;
    try
      {
        FileInputStream fstream = new FileInputStream(file);
        ObjectInputStream p =
          new ObjectInputStream(new GZIPInputStream(fstream));
        // skip header...
        p.readObject();
        // here comes the data
        erg = (Definition)p.readObject();
        p.close();
        fstream.close();
      }
    catch (Exception e)
      {
        System.err.println("Error reading file: "+file.toString());
        System.err.println(e.toString());
      }
    return erg;
  }

  private String[] loadHeader(File file)
  {
    if (file == null || !file.exists()) return null;
    String[] result = null;
    try
      {
        FileInputStream fstream = new FileInputStream(file);
        ObjectInputStream p =
          new ObjectInputStream(new GZIPInputStream(fstream));
        // read header...
        result = (String[])p.readObject();
        // thats it! -> ignore the rest...
        p.close();
        fstream.close();
      }
    catch (Exception e)
      {
        // System.err.println("Error reading file: "+file.toString());
        // System.err.println(e.toString());
      }
    return result;
  }

  // tree walker:
  private void resolveTypes(Definition def)
  {
    //if (def instanceof HasImports)
    //System.err.println("currentUnit: "+def);
    if (def == null) return;
    def.resolveTypes(this);
    if (def instanceof MultiDef)
      {
        ArrayList<Definition> defs = ((MultiDef)def).getDefs();
        int length = defs.size();
        for (int i = 0; i < length; i++)
          resolveTypes(defs.get(i));
      }
    else
      {
        if (def instanceof ScopeDef && !(def instanceof TypeParameterDef))
          {
            pushScope(def);
            callContext.push(def);
            // The type parameters first: the signatures of the others use
            // the erasures of the type parameters, which are their bounds.
            Collection<Definition> children =
              ((ScopeDef)def).getChildren().values();
            for (Definition child : children)
              if (child instanceof TypeParameterDef) resolveTypes(child);
            for (Definition child : children)
              if (!(child instanceof TypeParameterDef)) resolveTypes(child);
            callContext.pop();
            popScope();
          }
      }
    registerDefinition(def);
  }

  private void registerDefinition(Definition def)
  {
    String signature = def.getSignature();
    //if (!getFile().equals(def.getFile())) return;  ... hmmm, stattdessen:
    if (def.getTable() == null) { return; }   // external definition
    if (signature != null) { saveSignature(signature, def); }
    /*else
      System.err.println("entered: "+signature); */
  }

  // tree walker:
  void resolveReferences(Definition def)
  {
    // a type parameter has no references of its own and is no class
    if (def instanceof TypeParameterDef) { return; }
    if (def instanceof MultiDef)
      {
        ArrayList<Definition> defs = ((MultiDef)def).getDefs();
        int length = defs.size();
        for (int i = 0; i < length; i++)
          {
            resolveReferences(defs.get(i));
          }
      }
    else
      {
        if (def instanceof ScopeDef)
          {
            //HasImports oldUnit = currentUnit;
            if (def instanceof ClassDef ||
                def instanceof InterfaceDef)
              {
                currentUnit = (HasImports)def;
              }
            pushScope(def);
            callContext.push(def);
            for (Definition child : ((ScopeDef)def).getChildren().values())
              {
                resolveReferences(child);
              }
            ((ScopeDef)def).resolveReferences(this); //only for scopes
            popScope();
            callContext.pop();
            //currentUnit = oldUnit;
          }
      }
  }

  ///////////////////////////////////////////////////////////////////////////
  // loading classes ////////////////////////////////////////////////////////
  ///////////////////////////////////////////////////////////////////////////

  private HashMap<String, File> classToSummary = null;

  private void findClassesInSummaries(VersionSet v)
  {
    classToSummary = new HashMap<>();
    for (VersionEntry entry : v)
      {
        File file = entry.getSummary();
        String[] classes = loadHeader(file);
        if (classes != null)
          for (int i=0; i<classes.length; i++)
            {
              classToSummary.put(classes[i], file);
              //System.err.println("loading: "+classes[i]);
            }
      }
  }

  HasImports loadClass(String name)
  {
    //System.err.println("  $$$ load class: " + name);
    //(new Exception()).printStackTrace(System.err);
    HasImports cl = loadedClasses.get(name);
    if (cl != null) { return cl; }

    if (classToSummary != null)
      {
        cl = loadSummary(name);
        if (cl != null) { return cl; }
      }
    try
      {
        cl = new DummyClass(Class.forName(name, false,
                                          this.getClass().getClassLoader()),
                            this);
        //System.err.println("  loaded: " + cl.toString());
      }
    catch (ClassNotFoundException e)
      {
        return null;
      }
    addToLoadedClasses(cl);
    return cl;
  }

  /** Try to find the class in the "classToSummary" HashMap. */
  private HasImports loadSummary(String name)
  {
    File summary = classToSummary.get(name);
    if (summary == null || !summary.exists()) { return null; }
    // ok, we found an existing summary file - lets load it!
    findName(load(summary));
    HasImports cl = loadedClasses.get(name);
    // System.err.println(name + " - " + cl);
    return cl;
  }

  // tree walker:
  private void findName(Definition def)
  {
    if (def == null ||
        !(def instanceof HasImports || def instanceof PackageDef))
      {
        return;
      }

    if (def instanceof HasImports &&
        !((HasImports)def).getModifiers().isPrivate())
      {
        //System.err.println(" - "+def);
        HasImports save = currentUnit;
        currentUnit = (HasImports)def;
        addToLoadedClasses((HasImports)def);
        resolveTypes(def);
        currentUnit = save;
      }

    if (def instanceof MultiDef)
      {
        ArrayList<Definition> defs = ((MultiDef)def).getDefs();
        int length = defs.size();
        for (int i = 0; i < length; i++)
          {
            findName(defs.get(i));
          }
      }
    else
      {
        if (def instanceof ScopeDef)
          {
            for (Definition child : ((ScopeDef)def).getChildren().values())
              {
                findName(child);
              }
          }
      }
  }

  ///////////////////////////////////////////////////////////////////////////
  // the following methods are used for resolving (lower level) /////////////
  ///////////////////////////////////////////////////////////////////////////

  public Definition lookup(TokenAST ref)
  {
    //System.err.println("------------------------------------------------------------------------------");
    Definition d = null;
    // A tree that a syntax error left incomplete may have a shape that
    // expressionType or the walker does not expect: then this reference
    // stays unresolved, and the others are resolved.
    try { d = expressionType(ref); }
    catch (RuntimeException e)
      {
        System.err.println("Cannot resolve " + traverse(ref, true) + ": " + e);
      }
    //System.err.println("TREE: "+traverse(ref, false)+"\nTYPE: "+d);

    try
      {
        //System.err.println("  Walking:");
        walker.walk(ref, true);
      }
    catch (RuntimeException e)
      {
        System.err.println("Cannot walk " + traverse(ref, true) + ": " + e);
      }
    catch (org.antlr.runtime.RecognitionException e)
      {
        System.err.println("-- Error in Tree-Walker -------------------");
        System.err.println("TREE: "+traverse(ref, true)+"\nTYPE: "+d);
        e.printStackTrace(System.err);
        System.err.println("-------------------------------------------");
      }
    //System.err.println();
    return d;
  }

  public Definition lookupLabel(Reference ref)
  {
    //System.err.println("------------------------------------------------------------------------------");
    // traverse scopes up to method-level
    ScopeDef scope = currentScope();
    while (scope != null)
      {
        Definition def =
          (Definition)scope.getChildren().get(ref.getAtom().getText());
        if (def != null)
          {
          if (def instanceof MultiDef)
            {
              ArrayList<Definition> defs = ((MultiDef)def).getDefs();
              int length = defs.size();
              for (int i = 0; i < length; i++) {
                Object o = defs.get(i);
                if (def instanceof LabelDef) return def;
              }
            }
          else
            if (def instanceof LabelDef) { return def; }
          }
        if (scope instanceof MethodDef &&
            scope.getParentScope() instanceof HasImports)
          {
            break;
          }
        scope = scope.getParentScope();
      }
    return null;
  }

  PrimitiveDef buildinResolve(Reference ref)
  {
    if (ref == null || ref.getNextScope() != null) { return null; }
    String name = ref.getText();
    PrimitiveDef erg = null;
    if      (name.equals("boolean")) { erg = pBoolean; }
    else if (name.equals("double"))  { erg = pDouble; }
    else if (name.equals("float"))   { erg = pFloat; }
    else if (name.equals("long"))    { erg = pLong; }
    else if (name.equals("int"))     { erg = pInt; }
    else if (name.equals("short"))   { erg = pShort; }
    else if (name.equals("byte"))    { erg = pByte; }
    else if (name.equals("char"))    { erg = pChar; }
    else if (name.equals("void"))    { erg = pVoid; }
    //if (erg != null) {
    //    { erg = ArrayDef.getArrayOf(erg, ref.getDimension(), this); }
    //    return erg;
    //}
    return erg;
  }

  /** The type ref names where the scope current now is. */
  HasImports resolveType(Reference ref)
  {
    return resolveType(ref, currentScope());
  }

  /** The type ref names in context, the scope it is used in. */
  HasImports resolveType(Reference ref, ScopeDef context)
  {
    // Algorithm:
    //primitive? yes: -> easy
    //type parameter of the context or a scope around it? yes: -> easy
    //full qualified?
    //yes: -> easy
    //no: traverse scopes, finally (on top-level) check imports

    for (Reference tmp=ref; tmp!=null; tmp=tmp.getNextScope())
      tmp.setPureReference(true);

    PrimitiveDef prim = buildinResolve(ref);
    if (prim != null) return prim;

    HasImports local =
      findLocalType(ref, context != null ? context : currentScope());
    if (local != null) return local;

        //System.err.println("Resolving: "+ref);

    if (ref.getNextScope() != null)
      {
        HasImports def = loadClass(ref.getText());
        if (def != null)
          {
            //System.err.println("  resolved: " + def.toString());
            return def;
          }
      }

    // inheritance
    HasImports cl =
      findInnerClass(ref, findNextClass((ScopeDef)callContext.peek()));
    if (cl != null)
      {
        //System.err.println("  resolved: " + cl.getQualifiedName());
        return cl;
      }

    // traverse scopes...
    ScopeDef scope = currentScope();
    if (!(scope instanceof HasImports))
      {
        while (scope != null &&
               !(scope instanceof HasImports ||
                 scope instanceof PackageDef))
          {
            scope = scope.getParentScope();  // find next class/interf/pkg
          }
      }
    while (scope != null)
      {
        Definition def =
          (Definition)scope.getChildren().get(ref.getName());
        if (def != null && def instanceof HasImports)
          {
            Reference next = ref.getNextScope();
            while (next != null && def != null)
              {  // inner class???
                def = (Definition)((HasImports)def).getChildren().
                  get(next.getName());
                if (def instanceof MultiDef)
                  {
                    ArrayList<Definition> defs = ((MultiDef)def).getDefs();
                    def = null;
                    for (int i = 0, l = defs.size(); i < l; i++)
                      {
                        if (defs.get(i) instanceof HasImports)
                          {
                            def = (HasImports)defs.get(i);
                          }
                      }
                  }
                else if (!(def instanceof HasImports))
                  {
                    def = null;
                  }
                next = next.getNextScope();
              }
            if (next == null && def != null)
              {
                //System.err.println("  resolved: "+def.toString());
                return (HasImports)def;
              }
          }
        if (scope instanceof PackageDef) { break; } // exit when on pkg-level
        scope = scope.getParentScope();
      }

    // now the imports...
    // explicit
    cl = (HasImports)currentUnit.importedClasses.get(ref.getText());
    if (cl != null)
      {
        //System.err.println("  resolved: "+cl.toString());
        return cl;
      }
    // inner
    cl = (HasImports)currentUnit.importedClasses.get(ref.getName());
    if (cl != null && ref.getNextScope() != null)
      {
        Reference next = ref.getNextScope();
        if ((cl = loadClass(cl.getQualifiedName()+"$"+
                            next.getText())) != null)
          {
            //System.err.println("  resolved: "+cl.toString());
            return cl;
          }
      }

    // the current package...
    // (the current package is stored in "pkg")
    /*HasImports*/ cl = loadClass(pkg.getQualifiedName().equals("") ?
                                  ref.getText() :
                                  pkg.getQualifiedName()+"."+
                                  ref.getText());
    if (cl != null)
      {
        //System.err.println("  resolved: "+cl.toString());
        return cl;
      }
    // inner
    /*HasImports*/ cl = loadClass(pkg.getQualifiedName().equals("") ?
                                  ref.getName() :
                                  pkg.getQualifiedName()+"."+
                                  ref.getName());
    if (cl != null && ref.getNextScope() != null)
      {
        Reference next = ref.getNextScope();
        if ((cl = loadClass(cl.getQualifiedName() + "$ "+
                            next.getText())) != null)
          {
            //System.err.println("  resolved: "+cl.toString());
            return cl;
          }
      }

    // on demand   (algorithm: try and error...)
    //          System.err.println("  %%% current unit: "+currentUnit);
    //          for (Enumeration e=currentUnit.importedPackages.elements();
    //               e.hasMoreElements();)
    //            {
    //              PackageDef pkg = (PackageDef)e.nextElement();
    //              System.err.println("      "+pkg.getQualifiedName());
    //            }
    for (PackageDef pkg : currentUnit.importedPackages.values())
      {
        // System.err.println("  $$$ on demand: "+pkg.getQualifiedName()+
        //                    " - "+ref.getText());
        /*HasImports*/ cl = loadClass(pkg.getQualifiedName() + "." +
                                      ref.getText());
        if (cl != null)
          {
            //System.err.println("  resolved: "+cl.toString());
            return cl;
          }
        // inner:
        /*HasImports*/ cl = loadClass(pkg.getQualifiedName()+"."+
                                      ref.getName());
        if (cl != null && ref.getNextScope() != null)
          {
            Reference next = ref.getNextScope();
            if ((cl = loadClass(cl.getQualifiedName() + "$" +
                                next.getText())) != null)
              {
                //System.err.println("  resolved: "+cl.toString());
                return cl;
              }
          }
      }
    //System.err.println("  not resolved: "+cl);
    return cl;
  }

  /** The type that ref names in scope, if a declaration around it gives
   ** it: a type parameter of the innermost generic method, constructor or
   ** class around it, or a local class of a method or block around it,
   ** declared before ref, with its member classes for a qualified ref.  A
   ** member class of a class in between hides the scopes outside. */
  private HasImports findLocalType(Reference ref, ScopeDef scope)
  {
    if (ref == null) return null;
    boolean simple = ref.getNextScope() == null;
    for
      (; scope != null && !(scope instanceof PackageDef);
       scope = scope.getParentScope())
      {
        Definition def = scope.getChildren().get(ref.getName());
        if (def == null) { continue; }
        ArrayList<Definition> defs;
        if (def instanceof MultiDef) { defs = ((MultiDef)def).getDefs(); }
        else defs = new ArrayList<>(List.of(def));
        for (Definition one : defs)
          {
            if (simple && one instanceof TypeParameterDef)
              {
                return (HasImports)one;
              }
          }
        if (scope instanceof HasImports)
          {
            for (Definition one : defs)
              {
                if (one instanceof HasImports)
                  {
                    return null;  // a member class
                  }
                continue;
              }
          }
        for (Definition one : defs)
          {
            if (one instanceof HasImports && declaredBefore(one, ref))
              {
                return memberClass((HasImports)one, ref.getNextScope());
              }
          }
      }
    return null;
  }

  /** Whether def comes before ref in the file, or either has no token. */
  private static boolean declaredBefore(Definition def, Reference ref)
  {
    if (def.getAtom() == null || ref.getAtom() == null) { return true; }
    return ((de.allerton.analysis.parser.Token)def.getAtom()).getPosition() <
      ((de.allerton.analysis.parser.Token)ref.getAtom()).getPosition();
  }

  /** The member class of cl that next names, with the member classes of
   ** that for the scopes after next, or cl itself for no next. */
  private static HasImports memberClass(HasImports cl, Reference next)
  {
    for (; next != null && cl != null; next = next.getNextScope())
      {
        Definition def = cl.getChildren().get(next.getName());
        cl = null;
        if (def instanceof MultiDef)
          {
            for (Definition one : ((MultiDef)def).getDefs())
              {
                if (one instanceof HasImports &&
                    !(one instanceof TypeParameterDef))
                  {
                    cl = (HasImports)one;
                  }
              }
          }
        else if (def instanceof HasImports &&
                 !(def instanceof TypeParameterDef))
          {
            cl = (HasImports)def;
          }
      }
    return cl;
  }

  ///////////////////////////////////////////////////////////////////////////
  // type arguments of generic types ////////////////////////////////////////
  ///////////////////////////////////////////////////////////////////////////

  /** The most supertypes looked at to bind the type parameters of one. */
  private static final int MAX_SUPERTYPES = 256;

  /** The deepest type looked at in a reflected type. */
  private static final int MAX_DEPTH = 16;

  /** The type raw, the resolution of ref in context, with the type
   ** arguments of ref, if it has the right number of them. */
  HasImports parameterize(HasImports raw, Reference ref, ScopeDef context)
  {
    if (raw == null || ref == null) return raw;
    Reference[] arguments = ref.getLastScope().getTypeArguments();
    if (arguments == null || arguments.length == 0 ||
        arguments.length != raw.getTypeParameters().size())
      {
        return raw;  // raw, or the diamond of Java 7
      }
    HasImports[] types = new HasImports[arguments.length];
    boolean known = false;
    for (int i = 0; i < arguments.length; i++)
      {
        if (arguments[i] == null) { continue; }  // a wildcard
        HasImports type = resolveType(arguments[i], context);
        if (type == null || type instanceof PrimitiveDef &&
            arguments[i].getDimension() == 0)
          {
            continue;
          }
        types[i] = getArrayOf(parameterize(type, arguments[i], context),
                              arguments[i].getDimension());
        known = true;
      }
    return (known ? new ParameterizedDef(raw, types, this) : raw);
  }

  /** The type of a reflected type, with its type parameters and type
   ** arguments; a type parameter of a method is erased. */
  HasImports reflectedType(java.lang.reflect.Type type)
  {
    return reflectedType(type, 0);
  }

  private HasImports reflectedType(java.lang.reflect.Type type, int depth)
  {
    if (type == null || depth > MAX_DEPTH) { return null; }
    if (type instanceof Class)
      {
        Class<?> cl = (Class<?>)type;
        if (cl.isArray())
          return arrayOf(reflectedType(cl.getComponentType(), depth + 1));
        if (cl.isPrimitive()) { return primitive(cl); }
        return loadClass(cl.getName());
      }
    if (type instanceof java.lang.reflect.ParameterizedType)
      {
        java.lang.reflect.ParameterizedType parameterized =
          (java.lang.reflect.ParameterizedType)type;
        HasImports raw = reflectedType(parameterized.getRawType(), depth + 1);
        java.lang.reflect.Type[] arguments =
          parameterized.getActualTypeArguments();
        if (raw == null || arguments.length != raw.getTypeParameters().size())
          {
            return raw;
          }
        HasImports[] types = new HasImports[arguments.length];
        for (int i = 0; i < arguments.length; i++)
          {
            types[i] = reflectedType(arguments[i], depth + 1);
          }
        return new ParameterizedDef(raw, types, this);
      }
    if (type instanceof java.lang.reflect.GenericArrayType)
      {
        return arrayOf(reflectedType(((java.lang.reflect.GenericArrayType)type).
                                     getGenericComponentType(),
                                     depth + 1));
      }
    if (type instanceof java.lang.reflect.WildcardType)
      {
        java.lang.reflect.WildcardType wildcard =
          (java.lang.reflect.WildcardType)type;
        java.lang.reflect.Type[] upper = wildcard.getUpperBounds();
        if (wildcard.getLowerBounds().length > 0 || upper.length == 0 ||
            upper[0] == Object.class)
          {
            return null;  // not known
          }
        return reflectedType(upper[0], depth + 1);
      }
    if (type instanceof java.lang.reflect.TypeVariable)
      {
        java.lang.reflect.TypeVariable<?> variable =
          (java.lang.reflect.TypeVariable<?>)type;
        Object declaration = variable.getGenericDeclaration();
        if (declaration instanceof Class)
          {
            HasImports owner = loadClass(((Class<?>)declaration).getName());
            if (owner != null)
              {
                for (TypeParameterDef parameter : owner.getTypeParameters())
                  {
                    if (parameter.getName().equals(variable.getName()))
                      {
                        return parameter;
                      }
                  }
              }
            return null;
          }
        // of a method or constructor: its erasure, the class of its first
        // bound, which may name it
        java.lang.reflect.Type bound = variable.getBounds()[0];
        while (bound instanceof java.lang.reflect.TypeVariable)
          {
            bound = ((java.lang.reflect.TypeVariable<?>)bound).getBounds()[0];
          }
        if (bound instanceof java.lang.reflect.ParameterizedType)
          {
            bound = ((java.lang.reflect.ParameterizedType)bound).getRawType();
          }
        return reflectedType(bound, depth + 1);
      }
    return null;
  }

  /** The array of component, or null for none. */
  private HasImports arrayOf(HasImports component)
  {
    return (component != null ? getArrayOf(component, 1) : null);
  }

  /** The primitive type of cl, a primitive class. */
  private PrimitiveDef primitive(Class<?> cl)
  {
    if      (cl == Boolean.TYPE)   { return pBoolean; }
    else if (cl == Byte.TYPE)      { return pByte; }
    else if (cl == Character.TYPE) { return pChar; }
    else if (cl == Short.TYPE)     { return pShort; }
    else if (cl == Integer.TYPE)   { return pInt; }
    else if (cl == Long.TYPE)      { return pLong; }
    else if (cl == Float.TYPE)     { return pFloat; }
    else if (cl == Double.TYPE)    { return pDouble; }
    else if (cl == Void.TYPE)      { return pVoid; }
    else                           { return null; }
  }

  /** The type member has where it is declared, with the type parameters
   ** it uses. */
  private HasImports declaredType(Definition member)
  {
    if (member instanceof DummyMethod)
      {
        return ((DummyMethod)member).getGenericType(this);
      }
    if (member instanceof DummyVariable)
      {
        return ((DummyVariable)member).getGenericType(this);
      }
    Object type = ((TypedDef)member).getType();
    return (type instanceof HasImports ? (HasImports)type : null);
  }

  /** The type of member, a variable or method, when it is accessed in
   ** receiver, or without one where the current scope is: its declared
   ** type with the type arguments of receiver for the type parameters of
   ** the class that declares it. */
  private HasImports memberType(Definition member, HasImports receiver)
  {
    HasImports type = declaredType(member);
    if (type == null || !(member.getParentScope() instanceof HasImports))
      return type;  // a local variable or parameter
    HasImports declaring = (HasImports)member.getParentScope();
    HashMap<TypeParameterDef, HasImports> bindings = null;
    if (receiver != null)
      {
        bindings = bindings(receiver, declaring);
      }
    else  // the class around, or one around that
      {
        for (HasImports cl = findNextClass(currentScope());
             cl != null && bindings == null;
             cl = findNextClass(cl.getParentScope()))
          {
            bindings = bindings(cl, declaring);
          }
      }
    return (bindings == null ? type : substitute(type, bindings));
  }

  /** The type arguments of type for the type parameters of declaring, a
   ** super type of type or type itself, or null if it is neither. */
  private HashMap<TypeParameterDef, HasImports> bindings(HasImports type,
                                                         HasImports declaring)
  {
    ArrayDeque<HasImports> queue = new ArrayDeque<>();
    Set<HasImports> seen = Collections.newSetFromMap(new IdentityHashMap<>());
    queue.add(type);
    while (!queue.isEmpty() && seen.size() < MAX_SUPERTYPES)
      {
        HasImports next = queue.poll();
        HasImports raw = ParameterizedDef.raw(next);
        if (raw == null || !seen.add(raw)) { continue; }
        HashMap<TypeParameterDef, HasImports> bindings =
          (next instanceof ParameterizedDef ?
           ((ParameterizedDef)next).bindings() : new HashMap<>());
        if (raw == declaring) { return bindings; }
        for (HasImports supertype : raw.getGenericSupertypes())
          {
            queue.add(substitute(supertype, bindings));
          }
      }
    return null;
  }

  /** type with the type parameters that bindings binds replaced. */
  private HasImports substitute(HasImports type,
                                HashMap<TypeParameterDef,
                                HasImports> bindings)
  {
    if (type == null || bindings.isEmpty()) { return type; }
    if (type instanceof TypeParameterDef)
      {
        HasImports argument = bindings.get(type);
        return (argument != null ? argument : type);
      }
    if (type instanceof ArrayDef)
      {
        HasImports component = ((ArrayDef)type).getComponent();
        HasImports substituted = substitute(component, bindings);
        return (substituted == component ? type : getArrayOf(substituted, 1));
      }
    if (type instanceof ParameterizedDef)
      {
        HasImports[] arguments = ((ParameterizedDef)type).getArguments();
        HasImports[] substituted = new HasImports[arguments.length];
        boolean changed = false;
        for (int i = 0; i < arguments.length; i++)
          {
            substituted[i] = substitute(arguments[i], bindings);
            changed |= substituted[i] != arguments[i];
          }
        return (changed ?
                new ParameterizedDef(((ParameterizedDef)type).getGeneric(),
                                     substituted, this) :
                type);
      }
    return type;
  }

  /** this routine traverses the inheritence hierarchy and looks for inner
     * classes.  */
  private HasImports findInnerClass(Reference ref, ScopeDef cl)
  {
    //System.err.println("  findInnerClasses: "+ref);
    while (cl != null)
      {
        Definition def = null;
        if (cl instanceof DummyClass)
          {
            def = loadClass(cl.getQualifiedName() + "$" + ref.getName());
            if (def != null && def instanceof HasImports)
              {
                Reference next = ref.getNextScope();
                while (next != null && def != null)
                  {  // inner class???
                    def = loadClass(def.getQualifiedName()+"$"+
                                    next.getName());
                    next = next.getNextScope();
                  }
                if (next == null && def != null)
                  {
                    //System.err.println("  resolved: "+def.toString());
                    if (accessible(def)) { return (HasImports)def; }
                  }
              }
          }
        else
          {
            def = (Definition)cl.getChildren().get(ref.getName());
            if (def instanceof MultiDef)
              {
                ArrayList<Definition> defs = ((MultiDef)def).getDefs();
                def = null;
                for (int i=0, l=defs.size(); i<l; i++)
                  {
                    if (defs.get(i) instanceof HasImports)
                      {
                        def = (HasImports)defs.get(i);
                      }
                  }
              }
            if (def != null && def instanceof HasImports)
              {
                Reference next = ref.getNextScope();
                while (next != null && def != null)
                  {  // inner class???
                    def = (Definition)((HasImports)def).getChildren().
                      get(next.getName());
                    if (def instanceof MultiDef)
                      {
                        ArrayList<Definition> defs = ((MultiDef)def).getDefs();
                        def = null;
                        for (int i=0, l=defs.size(); i<l; i++)
                          {
                            if (defs.get(i) instanceof HasImports)
                              {
                                def = (HasImports)defs.get(i);
                              }
                          }
                      }
                    else if (!(def instanceof HasImports))
                      {
                        def = null;
                      }
                    next = next.getNextScope();
                  }
                if (next == null && def != null)
                  {
                    //System.err.println("  resolved: "+def.toString());
                    if (accessible(def))
                      {
                        return (HasImports)def;
                      }
                  }
              }
          }
        if (cl instanceof PackageDef || cl == null)
          break; // exit when on pkg-level

        // inheritance:
        HasImports tmp = null;
        if (cl instanceof ClassDef &&
            ((ClassDef)cl).getSuperClass() != null &&
            ((ClassDef)cl).getSuperClass() instanceof ScopeDef)
          {
            // TODO:
            // hier gibt es ein problem mit zirkulaeren definitionen. es
            // vorkommen, dass hier die superklasse noch nicht aufgeloest
            // wurde -> (cl.getSuperClass instanceof Reference) !!!
            //System.err.println("TEST: "+cl);
            tmp = findInnerClass(ref, (ScopeDef)((ClassDef)cl).
                                 getSuperClass());
          }
        if (cl instanceof DummyClass && !((DummyClass)cl).isInterface() &&
            ((DummyClass)cl).getSuperClass() != null)
          {
            tmp = findInnerClass(ref,
                                 (ScopeDef)((DummyClass)cl).
                                 getSuperClass());
          }
        if (tmp != null)
          {
            //System.err.println("  resolved: "+tmp.toString());
            return tmp;
          }
        cl = cl.getParentScope();
      }
    return null;
  }

  void addReferences(Reference ref, Definition def)
  {
    if (ref.getAtom() == null) { return; }
    if (!def.isLocal())
      {
        ref.setDefinition(def);
        if (def instanceof DummyMethod || def instanceof DummyClass ||
            def instanceof DummyVariable || def instanceof PrimitiveDef)
          {
            return;
          }
        // System.err.println("  NICHT LOKAL: "+def);
        // return;
        saveExternalDefinition(def);
      }
    ArrayDeque<Reference> stack = new ArrayDeque<>();
    while (ref != null)
      {
        stack.push(ref);
        ref = ref.getNextScope();
      }
    while (!stack.isEmpty())
      {
        ref = stack.pop();
        if (ref.getName().equals(def.getName()))
          {
            def.addReference(ref);
          }
        else
          {
            throw
              new RuntimeException("Error in SymbolTable.addReferences");
          }
        def = def.getParentScope();
        if (def == null || ((ScopeDef)def).getDorBScope()) { return; }
      }
  }

  void addReference(Reference ref, Definition def)
  {
    //System.err.println("  REF: "+ref);
    if (ref.getAtom() == null) { return; }
    if (!def.isLocal())
      {
        ref.setDefinition(def);
        if (def instanceof DummyMethod || def instanceof DummyClass ||
            def instanceof DummyVariable || def instanceof PrimitiveDef)
          {
            return;
          }
        //System.err.println("  NICHT LOKAL: "+def);
        // return;
        saveExternalDefinition(def);
      }
    if (ref.getName().equals(def.getName()))
      {
        def.addReference(ref);
      }
  }

  ///////////////////////////////////////////////////////////////////////////
  // the following methods are used to resolve the type of expressions //////
  ///////////////////////////////////////////////////////////////////////////

  // todo: split this method; it's to big!
  // excuse: it is so big because of the complicated structure of
  // postfix expressions.
  public HasImports postfixLookup(TokenAST expr)
  {
    int type = expr.getType();
    if (type != INODE_POSTFIX_EXPR && type != INODE_NAME)
      {
        throw
          new RuntimeException("Wrong type in postfixLookup(TokenAST)!");
      }

    //System.err.println("[[[[[[[");
    //System.err.println(expr);

    ArrayList<Object> children = null;
    TokenAST child = (TokenAST)expr.getFirstChild();
    if (child != null) children = new ArrayList<>();
    // flatten tree: (and resolve parameters)
    for (; child != null; child = (TokenAST)child.getNextSibling())
      {
        if (child.getType() != INODE_COMMENT)
          {
            //System.err.println("   "+((TokenAST)child));
            if (child.getType() == INODE_NAME ||
                child.getType() == INODE_PARAMETER_LIST)
              {
                TokenAST child2 = (TokenAST)child.getFirstChild();
                for (; child2 != null;
                     child2 = (TokenAST)child2.getNextSibling())
                  {
                    //System.err.println("     "+((TokenAST)child2));
                    if (child.getType() == INODE_NAME)
                      {
                        children.add(child2);
                      }
                    else
                      {
                        children.add(expressionType(child2));
                      }
                  }
              }
            else if (child.getType() == INODE_EXPRESSION)
              {
                expressionType(child);
              }
            else if (isTypeDecoration(child))
              {
                // the type arguments of a call, resolved on their own
              }
            else
              {
                children.add(child);
              }
          }
      }
    //System.err.println("]]]]]]]");

    // ok, we got to resolve this step by step.
    int length = children.size();
    Definition resolved = null;
    TokenAST lookahead = null;
    boolean static_context = this.static_context;
    for (int i = 0; i < length; i++)
      {
        HasImports[] parameter = null;
        child = (TokenAST)children.get(i);
        lookahead = (TokenAST)(i + 1 < length ? children.get(i + 1) : null);
        if (lookahead != null)
          {
            //System.err.println("  LOOKAHEAD: "+lookahead);
            switch (lookahead.getType())
              {
              case INC:
              case DEC:
              case DOT: i++; break;
              case LPAREN:
                int anz = 0;
                i++;  // start at the lookahead position
                for (int j = i;
                     !(children.get(j) instanceof TokenAST) ||
                       (((TokenAST)children.get(j)).getType() != RPAREN);
                     j++)
                  {
                    if (children.get(j) instanceof Definition)
                      {
                        anz++;
                      }
                  }
                parameter = new HasImports[anz];
                for (anz = 0;
                     !(children.get(i) instanceof TokenAST) ||
                       (((TokenAST)children.get(i)).getType() != RPAREN);
                     i++)
                  {
                    if (children.get(i) instanceof Definition)
                      {
                        parameter[anz++] = (HasImports)children.get(i);
                      }
                  }
                break;
              default:
              }
          }

        //System.err.println("  CHILD: "+child);
        //for (int q=0; parameter!=null && q<parameter.length; q++)
        //System.err.println("  PARAM"+q+": "+parameter[q]);
        switch (child.getType())
          {
          case INODE_PRIMARY_EXPR:
          case INODE_NEW_EXPR:
            resolved = expressionType(child);
            break;
          case IDENT:
            if (resolved instanceof ArrayDef &&
                child.getText().equals("length"))
              {
                resolved = pInt;
                break;
              }
            // the members are looked up in the generic type of a receiver
            // with type arguments, and their types get those arguments
            HasImports receiver = (resolved instanceof HasImports ?
                                   (HasImports)resolved : null);
            boolean changeScope = (resolved != null &&
                                   resolved instanceof ScopeDef);
            if (changeScope)
              {
                pushScope(receiver != null ?
                          ParameterizedDef.raw(receiver) :
                          resolved);
              }
            if (parameter == null)
              {
                resolved = variableLookup(child, static_context);
              }
            else
              {
                resolved = methodLookup(child, parameter,
                                        null, static_context);
              }
            //System.err.println("  TEST1: "+resolved);
            if (changeScope) { popScope(); }

            if (resolved != null && resolved instanceof TypedDef)
              {
                addReference((Reference)this.getRef(child), resolved);
                resolved = memberType(resolved, receiver);
              }
            break;
          case LITERAL_this:
            if (parameter != null)
              {
                resolved = findNextClass();
                if (resolved.getAtom() != null)
                  {
                    lookupScope.push((ScopeDef)resolved);
                    resolved = methodLookup((TokenAST)resolved.getAtom(),
                                            parameter, null, false);
                    lookupScope.pop();
                  }
                resolved = findNextClass();
              }
            else if (!static_context)
              {
                resolved = findNextClass();
              }
            break;
          case LITERAL_super:
            if (parameter != null)
              {
                resolved = (HasImports)
                  ((ClassDef)findNextClass((Definition)callContext.
                                           peek())).getSuperClass();
                if (resolved != null && resolved.getAtom() != null)
                  {
                    lookupScope.push((ScopeDef)resolved);
                    methodLookup((TokenAST)resolved.getAtom(), parameter,
                                 null, false);
                    lookupScope.pop();
                  }
              }
            else if (!static_context)
              {
                resolved = (HasImports)
                  ((ClassDef)findNextClass((Definition)callContext.
                                           peek())).getSuperClass();
              }
            break;
          case LITERAL_class:
            resolved = loadClass("java.lang.Class");
            break;
          case LBRACK:
            while (!(children.get(i) instanceof TokenAST) ||
                   (((TokenAST)children.get(i)).getType() != RBRACK))
              {
                i++;
              }
            if (resolved instanceof ArrayDef)
              {
                resolved = ((ArrayDef)resolved).getComponent();
              }
            else
              {
                //System.err.println("  Error getting array component!");
              }
            break;
          case INC:
          case DEC:
          case DOT:  // is this ok?
            break;  // just ignore them...
          default:
            //System.err.println("  --default--> "+child);
          }
        static_context = false;
        if (resolved == null)
          {
            if (i != 1 || child.getType() != IDENT)
              {
                //System.err.println("OK, we have nothing resolved. "+
                //           "Let�s stop here!  "+i);
                break;
              }
            // First check if the child-IDENT is a type:
            Reference ref = (Reference)this.getRef(child);
            ref.setNextScope(null);
            resolved = resolveType(ref);
            if (resolved == null)
              {  // ok, this is full qualified
                for (int j = i; j < length; j++)
                  { // find a minimum match
                    child = (TokenAST)children.get(j);
                    if (child.getType() != IDENT && child.getType() != DOT)
                      {
                        break;
                      }
                    if (child.getType() != IDENT)
                      {
                        continue;
                      }
                    Reference help = (Reference)this.getRef(child);
                    help.setNextScope(null);
                    ref.addScope(help);
                    //System.err.print("Testing: "+ref.getText());
                    resolved = resolveType(ref);
                    if (resolved == null)
                      {
                        //System.err.println("   not found.");
                      }
                    else
                      {
                        addReferences(ref,resolved);
                        //System.err.println("   found!");
                        i = j;
                        break;
                      }
                  }
              }
            else
              {
                addReference(ref, resolved);
              }
            static_context = true;
          }
        //System.err.println("  TEST: "+child+" -> "+
        //                       resolved);
        if (resolved == null) { break; }
      }
    return (HasImports)resolved;
  }

  private HasImports primaryLookup(TokenAST expr)
  {
    int type = expr.getType();
    if (type != INODE_PRIMARY_EXPR)
      {
        throw
          new RuntimeException("Wrong type in primaryLookup(TokenAST)!");
      }

    // remove possible comments
    TokenAST[] children = new TokenAST[3];
    TokenAST child = (TokenAST)expr.getFirstChild();
    int n = 0;
    //int arraydim = 0;   not necessary!
    try
      {
        for (; child != null; child = (TokenAST)child.getNextSibling())
          {
            if (child.getType() != INODE_COMMENT)
              {
                if (child.getType() == LBRACK)
                  {
                    //arraydim++;
                  }
                else if (child.getType() != RBRACK)
                  {
                    children[n++] = child;
                  }
              }
          }
      }
    catch (ArrayIndexOutOfBoundsException e)
      {
        System.err.println("ERROR: "+traverse(expr, true));
        throw e;
      }

    // possibilities:
    // 1)  LPAREN expression RPAREN
    // 2)  builtInType (LBRACK RBRACK)* DOT "class"

    if (children[0].getType() == LPAREN)
      { // possibility #1
        return expressionType(children[1]);
      }
    else
      { // possibility #2
        return loadClass("java.lang.Class");
        // we don't need to look into details...
      }
  }

  // the children of a node, without its comments
  private ArrayList<TokenAST> expr2vector(TokenAST expr)
  {
    ArrayList<TokenAST> children = new ArrayList<>();
    TokenAST child = (TokenAST)expr.getFirstChild();
    for (; child != null; child = (TokenAST)child.getNextSibling())
      {
        if (child.getType() != INODE_COMMENT)
          {
            children.add(child);
          }
      }
    return children;
  }

  private HasImports newLookup(TokenAST expr)
  {
    if (expr.getType() != INODE_NEW_EXPR)
      {
        throw new RuntimeException("Wrong type in newLookup(TokenAST)!");
      }

    ArrayList<TokenAST> children = expr2vector(expr);

    // We are looking at this:
    //      "new" ident "(" [parameterList] ")"
    // or:  "new" ident ( "[" [expression] "]" )+
    // where type arguments and annotations may come before ident.
    int at = 1;
    while (at < children.size() - 1 &&
           isTypeDecoration((TokenAST)children.get(at)))
      {
        at++;
      }
    TokenAST ident = (TokenAST)children.get(at);
    if (ident == null) { return null; }
    int type = ident.getType();
    HasImports def;
    switch (type)
      {
      case LITERAL_boolean: def = pBoolean; break;
      case LITERAL_byte:    def = pByte;    break;
      case LITERAL_char:    def = pChar;    break;
      case LITERAL_short:   def = pShort;   break;
      case LITERAL_int:     def = pInt;     break;
      case LITERAL_long:    def = pLong;    break;
      case LITERAL_float:   def = pFloat;   break;
      case LITERAL_double:  def = pDouble;  break;
      default:              def = null;
      }
    Token constructor = null;
    TokenAST params = null;
    if (def == null)
      {
        // Resolve class and find constructor name
        Reference ref = expr2ref(ident);
        if (ref == null) return null;
        //System.err.println("Reference: "+ref);
        constructor = (Token)ref.getLastScope().getAtom();
        // needed vor lookup
        //System.err.println("Constructorname: "+constructor);
        def = resolveType(ref);
        if (def == null) { return null; }
        addReferences(ref,def);
        // Resolve Parameters
        params = (TokenAST)expr.getFirstChild();
        while (params != null &&
               params.getType() != RPAREN &&
               params.getType()!= INODE_PARAMETER_LIST)
          params = (TokenAST)params.getNextSibling();
      }
    //System.err.println("Type: "+def);
    if (params == null)
      {
        // apparently we are facing an array...
        int dimensions = 0;
        int length = children.size();
        for (int i =0; i < length; i++)
          {
            Object o = children.get(i);
            if (o instanceof TokenAST)
              {
                if (((TokenAST)o).getType() == LBRACK) dimensions++;
                if (((TokenAST)o).getType() == INODE_EXPRESSION)
                  expressionType((TokenAST)o);
              }
          }
        return getArrayOf(def, dimensions);
      }
    else
      {
        HasImports[] parameter = null;
        if (params.getType() != RPAREN)
          {
            ArrayList<TokenAST> vParams = expr2vector(params);
            int anz = 0;
            for (int i = 0; i < vParams.size(); i++)
              {
                //System.err.println(" ### "+traverse(help)+"  "+anz+
                //"  "+help.getType());
                if (((TokenAST)vParams.get(i)).getType() == INODE_EXPRESSION)
                  {
                    anz++;
                  }
              }
            parameter = new HasImports[anz];
            anz = 0;
            for (int i = 0; i < vParams.size(); i++)
              if (((TokenAST)vParams.get(i)).getType() == INODE_EXPRESSION)
                {
                  parameter[anz++] =
                    (HasImports)expressionType(vParams.get(i));
                }
          }
        // we do not need to lookup the Constructor of a DummyClass
        // do we need to lookup the constructor anyway??  YES!
        if (!(def instanceof DummyClass))
          {
            // lookup Constructor:
            lookupScope.push(def);
            Definition test= methodLookup(constructor, parameter, null,
                                          false);
            lookupScope.pop();
            Reference tmp;
            if (test != null &&
                (tmp=(Reference)lookupRef((Atom)constructor)) != null)
              {
                tmp.setDefinition(test);
              }
          }
        return def;  // the value is the constructed object
      }
  }

  // variable lookup
  // not for methods, since method-lookup is dependent on the parameters
  private Definition variableLookup(Token tok, boolean static_context)
  {
    // try to find a simple definition
    // traverse scopes...
    ScopeDef scope =
      (lookupScope.isEmpty() ? currentScope() : lookupScope.peek() );
    for (; scope != null; scope = scope.getParentScope())
      {
        Definition def =
          (Definition)scope.getChildren().get(tok.getText());
        Iterator<Definition> multi = null;
        if (def != null && def instanceof MultiDef)
          {
            multi = ((MultiDef)def).getDefs().iterator();
            def = multi.next();
          }
        for (; def != null;
             def = (multi==null || !multi.hasNext() ?
                    null : multi.next()))
          {
            // we are not looking for methods or classes:
            if (!(def instanceof VariableDef)) { continue; }

            // check if the rest is ok
            if ((def.getAtom() != null) &&
                (def.getParentScope() == callContext.peek()) &&
                (((de.allerton.analysis.parser.Token)def.getAtom()).
                 getPosition() >
                 (((de.allerton.analysis.parser.Token)tok).getPosition())))
              {
                continue;
              }

            // check for "static"ness
            Modifiers mods = ((VariableDef)def).getModifiers();
            if (mods != null && static_context && !mods.isStatic())
              {
                continue;
              }

            if (!accessible(def)) { continue; }

            return def;
          }
        if (scope instanceof HasImports)
          {  // inheritance!
            if (scope instanceof ClassDef)
              {
                HasImports sClass =
                  (HasImports)((ClassDef)scope).getSuperClass();
                if (sClass != null && !lookupScope.contains(sClass))
                  {
                    lookupScope.push(sClass);
                    def = variableLookup(tok,static_context);
                    lookupScope.pop();
                    if (def != null) { return def; }
                  }
              }
            Object[] sInter =
              ((HasImports)scope).getSuperInterfaces();
            for (int i = 0; sInter != null && i < sInter.length; i++)
              {
                // an interface that was not resolved is null:
                // nothing to look in
                if (sInter[i] != null && !lookupScope.contains(sInter[i]))
                  {
                    lookupScope.push((ScopeDef)sInter[i]);
                    def = variableLookup(tok,static_context);
                    lookupScope.pop();
                    if (def != null) { return def; }
                  }
              }
          }
        if (scope instanceof PackageDef || // exit when on pkg-level
            !lookupScope.isEmpty())
          {
            break;
          }
      }

    return null;
  }

  // methodLookup can handle: overloading, inheritance
  private MethodDef methodLookup(Token tok, HasImports[] params,
                                 MethodDef bestSoFar, boolean static_context)
  {
    // try to find a method definition
    if (tok.getType() == LITERAL_this)
      {
        //System.err.println("  this in MethodLookup!!!");
        return null;
      }
    ScopeDef scope =
      (lookupScope.isEmpty() ? currentScope() : lookupScope.peek() );
    for (; scope != null; scope = scope.getParentScope())
      {
        Definition def =
          (Definition)scope.getChildren().get(tok.getText());
        Iterator<Definition> multi = null;
        if (def != null && def instanceof MultiDef)
          {
            multi = ((MultiDef)def).getDefs().iterator();
            def = multi.next();
          }
        for (; def != null;
             def = (multi == null || !multi.hasNext() ? null : multi.next()))
          {
            // we are looking for methods:
            if (def instanceof MethodDef)
              {
                Modifiers mods = ((MethodDef)def).getModifiers();
                if (mods != null && static_context && !mods.isStatic())
                  {
                    continue;
                  }
                if (!accessible(def))
                  {
                    continue;
                  }
                bestSoFar =
                  challengeMethod(bestSoFar, (MethodDef)def, params);
              }
          }
        if (scope instanceof HasImports)
          {  // inheritance!
            if (scope instanceof ClassDef)
              {
                HasImports sClass =
                  (HasImports)((ClassDef)scope).getSuperClass();
                if (sClass != null && !lookupScope.contains(sClass))
                  {
                    lookupScope.push(sClass);
                    bestSoFar =
                      methodLookup(tok, params, bestSoFar, static_context);
                    lookupScope.pop();
                  }
              }
            Object[] sInter =
              ((HasImports)scope).getSuperInterfaces();
            for (int i = 0; sInter != null && i < sInter.length; i++)
              {
                // an interface that was not resolved is null:
                // nothing to look in
                if (sInter[i] != null && !lookupScope.contains(sInter[i]))
                  {
                    lookupScope.push((ScopeDef)sInter[i]);
                    bestSoFar =
                      methodLookup(tok, params, bestSoFar, static_context);
                    lookupScope.pop();
                  }
              }
          }
        if (scope instanceof PackageDef || // exit when on pkg-level
            !lookupScope.isEmpty())
          {
            break;
          }
      }

    return bestSoFar;
  }

  private MethodDef challengeMethod(MethodDef bestSoFar,
                                    MethodDef challenger,
                                    HasImports[] params)
  {
    Object[] challParams = challenger.getParameters(this);
    //System.err.println(" challenge: "+bestSoFar+" vs "+challenger);
    if (bestSoFar == null)
      {
        if (applicable(challParams, params))
          {
            return challenger;
          }
        else
          {
            return null;
          }
      }
    while (bestSoFar.getName().equals("setVersionSet"))
      {
        break;//-point
      }
    if (params == null || params.length == 0)
      {
        return bestSoFar;
      }
    Object[] bestSoFarParams = bestSoFar.getParameters(this);
    if (applicable(challParams, params) &&
        applicable(bestSoFarParams, challParams) &&
        !applicable(challParams, bestSoFarParams))
      {
        return challenger;
      }
    else
      {
        return bestSoFar;
      }
  }

  private boolean applicable(Object[] formals, Object[] actuals)
  {
    if ((formals == null && actuals==null) ||
        (formals!=null && formals.length==0 && actuals==null) ||
        (actuals!=null && actuals.length==0 && formals==null))
      {
        return true;
      }
    if (formals == null || actuals == null) { return false; }
    if (formals.length != actuals.length) { return false; }
    for (int i = 0; i < formals.length; i++)
      {
        HasImports formal =
          (HasImports)(formals[i] instanceof VariableDef ?
                       ((VariableDef)formals[i]).getType() :
                       formals[i]);
        HasImports actual =
          (HasImports)(actuals[i] instanceof VariableDef ?
                       ((VariableDef)actuals[i]).getType() :
                       actuals[i]);
        //System.err.println(" applicable: " + formal + " - " + actual);
        if (!applicable(formal, actual)) { return false; }
      }
    //System.err.println(" applicable: true");
    return true;
  }

  private boolean applicable(HasImports formal, HasImports actual)
  {
    // applicability is that of the types without type arguments
    formal = ParameterizedDef.raw(formal);
    actual = ParameterizedDef.raw(actual);
    //System.err.println(" FORMAL: "+formal.getQualifiedName()+
    //" ACTUAL: "+actual.getQualifiedName());
    if (formal == actual ||
        formal == anyType ||
        (actual == anyObjectType && !(formal instanceof PrimitiveDef)))
      {
        return true;
      }
    if (actual == anyType || actual == null || formal == null)
      {
        return false;
      }
    if (formal == anyObjectType)
      {
        throw new RuntimeException("Oops, formal == anyObjectType!");
      }
    if (formal instanceof TypeParameterDef)
      {
        // any type within the bounds, a primitive one being boxed
        if (actual instanceof PrimitiveDef) return actual != pVoid;
        HasImports object = loadClass("java.lang.Object");
        for (HasImports bound : ((TypeParameterDef)formal).getBounds())
          {
            if (bound != object && !applicable(bound, actual))
              {
                return false;
              }
          }
        return true;
      }
    if (actual instanceof ArrayDef  && formal instanceof ArrayDef)
      {
        // both are Arrays:
        HasImports actualC = ((ArrayDef)actual).getComponent();
        HasImports formalC = ((ArrayDef)formal).getComponent();
        if (actualC instanceof PrimitiveDef ||
            formalC instanceof PrimitiveDef)
          {
            return (actualC == formalC);
          }
        return applicable(formalC, actualC);
      }
    if (actual instanceof ClassDef)
      {
        HasImports sClass =
          (HasImports)((ClassDef)actual).getSuperClass();
        if (sClass != null && applicable(formal, sClass)) { return true; }
      }
    Object[] sInter = ((HasImports)actual).getSuperInterfaces();
    for (int i=0; sInter!=null && i<sInter.length; i++)
      {
        if (applicable(formal, (HasImports)sInter[i]))
          {
            return true;
          }
      }
    return false;
  }

  // check the modifiers:
  // (seems to work, but is not very well tested...)
  private boolean accessible(Definition def)
  {
    //System.err.println("Accessible?  "+def);
    Modifiers mods;
    if (def instanceof VariableDef)
      {
        mods = ((VariableDef)def).getModifiers();
      }
    else if (def instanceof MethodDef)
      {
        mods = ((MethodDef)def).getModifiers();
      }
    else
      {
        mods = ((HasImports)def).getModifiers();
      }
    if (mods == null) { return true; } // local variables...
    if (mods.isPublic())
      { // PUBLIC //
        //System.err.println("public!");
        return true; // thats easy...  :-)
      }
    else if (mods.isPrivate())
      { // PRIVATE //
        //System.err.println("private!");
        // check if the method is called from within the same object
        // or from the outer class (in case of an inner-class
        HasImports defObject = findNextClass(def);
        HasImports callObject = findNextClass((Definition)callContext.peek());
        while (defObject != null)
          {
            //System.err.println("  defObject: "+defObject);
            HasImports help = callObject;
            while (help != null)
              {
                //System.err.println("  callObject: "+help);
                if (help == defObject) return true;
                help = findNextClass(help.getParentScope());
              }
            defObject = findNextClass(defObject.getParentScope());
          }
        //System.err.println("NOT accessible!");
        return false;
      }
    else
      { // PROTECTED // and // PACKAGE //
        //System.err.println(mods.isProtected() ? "protected!":"package!");
        String defPackage = def.getPackageName();
        String callPackage = ((Definition)callContext.peek()).getPackageName();
        //System.err.println("  defPackage: "+defPackage);
        //System.err.println("  callPackage: "+callPackage);
        if (!mods.isProtected())
          {
            return defPackage.equals(callPackage);
          }
        if (defPackage.equals(callPackage))
          {
            return true;
          }
        // only PROTECTED // from now on
        // check inheritance
        HasImports defObject = findNextClass(def);
        HasImports refObject = findNextClass(currentScope());
        //System.err.println("  defObject: "+defObject);
        boolean found = false;
        while (refObject != null &&
               (refObject instanceof ClassDef ||
                refObject instanceof DummyClass))
          {
            //System.err.println("  refObject: "+refObject);
            if (refObject == defObject)
              {
                found = true;
                break;
              }
            if (refObject instanceof ClassDef)
              {
                refObject =
                  (HasImports)((ClassDef)refObject).getSuperClass();
              }
            else
              {
                // this is ugly, but necessary for �DummyClass�es:
                Object[] inters = refObject.getSuperInterfaces();
                int i;
                for (i = 0; inters != null && i < inters.length; i++)
                  {
                    if (!((HasImports)inters[i]).isInterface())
                      {
                        refObject = (HasImports)inters[i];
                        break;
                      }
                  }
                if (inters != null && i == inters.length) { refObject = null; }
              }
          }
        if (!found) { return false; }
        // OK, now we have to check if the successor is in the same package
        String refPackage = findNextClass(currentScope()).getPackageName();
        //System.err.println("  callPackage: "+callPackage);
        //System.err.println("  refPackage: "+refPackage);
        return refPackage.equals(callPackage);
      }
  }

//    private boolean equalParameters(Object[] params1, Object[] params2) {
//      if ((params1==null && params2==null) ||
//      (params1!=null && params1.length==0 && params2==null) ||
//      (params2!=null && params2.length==0 && params1==null))
//        return true;
//      if (params1 == null || params2 == null) return false;
//      if (params1.length != params2.length) return false;
//      for (int i=0; i<params1.length; i++) {
//        HasImports param1 =
//      (HasImports)(params1[i] instanceof VariableDef ?
//                   ((VariableDef)params1[i]).getType() :
//                   params1[i]);
//        HasImports param2 =
//      (HasImports)(params2[i] instanceof VariableDef ?
//                   ((VariableDef)params2[i]).getType() :
//                   params2[i]);
//        if (!applicable(param1, param2))
//      return false;
//      }
//      return true;
//    }
//    private boolean equalParameter(HasImports param1, HasImports param2) {
//      if (param1 == param2 ||
//      (param1==null && param2==null))
//        return true;
//      if (param1 == null || param2 == null)
//        return false;
//      if (param1 instanceof ArrayDef && param2 instanceof ArrayDef) {
//        // both are Arrays:
//        HasImports param1C = ((ArrayDef)param1).getComponent();
//        HasImports param2C = ((ArrayDef)param2).getComponent();
//        if (param1C instanceof PrimitiveDef ||
//        param2C instanceof PrimitiveDef) return (param1C==param2C);
//        return equalParameter(param1C, param2C);
//      }
//      return false;
//    }

  // this is intended to be called with a INODE_TYPE node as parameter in the
  // first place
  private Reference expr2ref(TokenAST expr)
  {
    Reference erg = null;
    // type arguments and annotations are not part of the name
    if (isTypeDecoration(expr)) { return null; }
    if (expr.getType() == IDENT)
      {
        erg = (Reference)this.getRef(expr);
        erg.setNextScope(null);
      }
    if ((expr = (TokenAST)expr.getFirstChild()) != null)
      {
        for (TokenAST expr2 = expr; (expr2 != null);
             expr2 = (TokenAST)expr2.getNextSibling())
          {
            //if (expr.getType == RPAREN || expr.getType() == RBRACK) break;
            Reference help = expr2ref(expr2);
            if (help != null) {
              if (erg != null) erg.addScope(help);
              else erg = help;
            }
          }
      }
    return erg;
  }

  private HasImports typeLookup(TokenAST expr)
  {
    int type = expr.getType();
    if (type != INODE_TYPE)
      {
        throw new RuntimeException("Wrong type in typeLookup(TokenAST)!");
      }

    TokenAST first = (TokenAST)expr.getFirstChild();
    while (first != null && isTypeDecoration(first))
      {
        first = (TokenAST)first.getNextSibling();
      }
    type = (first == null) ? IDENT : first.getType();
    HasImports def;
    switch (type)
      {
      case LITERAL_boolean: def = pBoolean; break;
      case LITERAL_byte:    def = pByte;    break;
      case LITERAL_char:    def = pChar;    break;
      case LITERAL_short:   def = pShort;   break;
      case LITERAL_int:     def = pInt;     break;
      case LITERAL_long:    def = pLong;    break;
      case LITERAL_float:   def = pFloat;   break;
      case LITERAL_double:  def = pDouble;  break;
      default:              def = null;
      }
    if (def == null)
      {
        Reference ref = expr2ref(expr);
        if (ref == null) return null;
        def = resolveType(ref);
        if (def == null) return null;
        addReferences(ref,def);
      }
    // now check for arrays...
    int dimensions = 0;
    for (TokenAST tmp = (TokenAST)expr.getFirstChild(); tmp != null;
         tmp = (TokenAST)tmp.getNextSibling())
      {
        if (tmp.getType() == LBRACK) { dimensions++; }
      }

    return getArrayOf(def, dimensions);
  }

  /**
   * Whether expr is the type arguments or annotation of a type or call,
   * which are resolved on their own.
   */
  private static boolean isTypeDecoration(TokenAST expr)
  {
    int type = expr.getType();
    return type == INODE_TYPE_ARGUMENTS || type == INODE_ANNOTATION;
  }

  // this method calculates the type of an expression
  HasImports expressionType(TokenAST expr)
  {
    int type = expr.getType();
    if (type == INODE_COMMENT) { return null; }

    // The expressions in a lambda or a switch expression are references
    // of their own; the type of these, of a method reference and of a
    // pattern is not calculated.
    switch (type)
      {
      case INODE_LAMBDA:
      case INODE_SWITCH_EXPR:
      case INODE_PATTERN:
      case INODE_TYPE_ARGUMENTS:
      case INODE_ANNOTATION:
        return null;
      case INODE_METHOD_REF:
        for (TokenAST child = (TokenAST)expr.getFirstChild(); child != null;
             child = (TokenAST)child.getNextSibling())
          {
            if (child.getType() != INODE_COMMENT)
              {
                expressionType(child);  // resolves the names in it
                break;
              }
          }
        return null;
      default:
      }

    //System.err.println("   ~~~ "+traverse(expr));
    ArrayList<Object> childrenTypes = null;
    TokenAST child = (TokenAST)expr.getFirstChild();
    if (type == INODE_POSTFIX_EXPR || type == INODE_TYPE ||
        type == INODE_PRIMARY_EXPR || type == INODE_NEW_EXPR)
      {
        child = null;
      }
    if (child != null) childrenTypes = new ArrayList<>();
    for (; child != null; child = (TokenAST)child.getNextSibling())
      {
        if (child.getType() != INODE_COMMENT)
          {
            Definition def = expressionType(child);
            childrenTypes.add(def==null ? (Object)child : (Object)def);
          }
      }
    // now the type of all children is known...!

    if (expr.getFirstChild() != null)
      {
        switch (type)
          {
          case INODE_COND_TEST_EXPR:
            // Expression1 "?" Expression2 ":" Expression3
            // first check Expression2 against anyObjectType (==null).
            // -> return (Expr2==anyObjectType ? Expr3 : Expr2);
            Object o;
            if (((o = childrenTypes.get(2)) != null) &&
                (o instanceof HasImports) && (o != anyObjectType))
              return (HasImports)o;
            if (((o = childrenTypes.get(4)) != null) &&
                (o instanceof HasImports) && (o != anyObjectType))
              return (HasImports)o;
            return null;

          case INODE_NEW_EXPR:
            return newLookup(expr);

          case INODE_CAST_EXPR:
            // "(" type ")" theRest
            //System.err.println(">>> "+childrenTypes.get(1));
            TokenAST tmp;
            if (childrenTypes.get(1) instanceof HasImports)
              {
                return (HasImports)childrenTypes.get(1);
              }
            else
              {
                if ((tmp = (TokenAST)childrenTypes.get(1)).getType() ==
                    INODE_NAME)
                  {
                    Reference ref =
                      (Reference)lookupRef((Atom)tmp.getFirstChild());
                    return resolveType(ref);
                  }
                else
                  {
                    return null;
                  }
              }

          case INODE_SHIFT_EXPR:
          case INODE_ADD_EXPR:
          case INODE_MULT_EXPR:
          case INODE_INCL_OR_EXPR:
          case INODE_EXCL_OR_EXPR:
          case INODE_AND_EXPR:
            // op1 op op2
            //System.err.println("BINOP: "+childrenTypes.get(0)+
            //         " %%% "+childrenTypes.get(2));
            if (childrenTypes.get(0) instanceof HasImports &&
                childrenTypes.get(2) instanceof HasImports)
              {
                lookupScope.push(baseScope);
                HasImports[] params = new HasImports[2];
                params[0] = (HasImports)childrenTypes.get(0);
                params[1] = (HasImports)childrenTypes.get(2);
                MethodDef def =
                  methodLookup((Token)childrenTypes.get(1),
                               params, null, false);
                lookupScope.pop();
                if (def == null)
                  {
                    System.err.println("Cannot find binary operation: "+
                                       ((TokenAST)childrenTypes.get(1)));
                    return null;
                  }
                return (HasImports)def.getType();
              }
            else { return null; } // better guess!?   todo

          case INODE_POSTFIX_EXPR:
          case INODE_NAME:
            return postfixLookup(expr);

          case INODE_PRIMARY_EXPR:
            return primaryLookup(expr);

          case INODE_ASSIGNMENT_EXPR:
            //System.err.println("Assignment: " + traverse(expr));
          case INODE_EXPRESSION:
          case INODE_CONSTANT:
            if (childrenTypes.get(0) instanceof HasImports)
              return (HasImports)childrenTypes.get(0);
            //System.err.println("AUA");
            return null;

          case INODE_TYPE:
            return typeLookup(expr);

          case INODE_LOGICAL_EXPR:
          case INODE_EQUAL_EXPR:
          case INODE_REL_EXPR:
          case INODE_INSTANCE_EXPR:
            return pBoolean;

          case INODE_UNARY_EXPR:
            if (childrenTypes.get(1) instanceof HasImports)
              {
                return (HasImports)childrenTypes.get(1);
              }
            else
              {
                return null;
              }

          case INODE_PARAMETER_LIST:
            throw new RuntimeException("ParameterList found! "+
                                       traverse(expr, true));
          default: System.err.println("Unknown TokenType: "+type);
          }
      }
    else
      { // expr.getType() >= 0
        switch (type)
          {
          case NUM_INT:
            return pInt;
          case CHAR_LITERAL:
            return pChar;
          case STRING_LITERAL:
            return loadClass("java.lang.String");
          case NUM_FLOAT:
            return pFloat;
          case LITERAL_true:
          case LITERAL_false:
            return pBoolean;
          case LITERAL_this:
            return findNextClass();
          case LITERAL_null:
            return anyObjectType;
          case LITERAL_super:
            return (HasImports)
              ((ClassDef)findNextClass((Definition)callContext.peek())).
              getSuperClass();
          default:
            return null;
          }
      }
    return null;
  }


  private HasImports findNextClass()
  {
    return findNextClass(currentScope());
  }

  HasImports findNextClass(Definition def)
  {
    while (def != null && !(def instanceof HasImports))
      {
        def = def.getParentScope();
      }
    return (HasImports)def;
  }

  // for testing...
  void printFullScope(Definition def, boolean printRefs, String space)
  {
    if (def instanceof MultiDef)
      {
        for (Definition one : ((MultiDef)def).getDefs())
          {
            printFullScope(one, printRefs, space+"   ");
          }
      }
    else
      {
        System.err.println(space + def.toString()/*getQualifiedName()*/);
        if (def instanceof ScopeDef)
          {
            if (printRefs)
              {
                System.err.print(space + ((ScopeDef)def).getUnresolvedText());
              }
            for (Definition child : ((ScopeDef)def).getChildren().values())
              {
                printFullScope(child, printRefs, space+"   ");
              }
          }
      }
  }

  void reportReferences()
  {
    for (de.allerton.analysis.parser.Reference r : this.references())
      {
        Reference ref = (Reference)r;
        Definition def = (Definition)ref.getDefinition();
        if (def != null &&
            !(def instanceof DummyVariable ||
              def instanceof DummyClass ||
              def instanceof DummyMethod))
          System.err.println(ref.getInfo() + " -> " + def + "\n   [" +
                             def.getQualifiedName() + "]");
      }
  }

  // helper function
  public static String traverse(TokenAST node, boolean printInodes)
  {
    String erg = ((printInodes || node.getFirstChild() == null) ?
                  node.getText() + " " :
                  "");
    if ((node = (TokenAST)node.getFirstChild()) != null)
      {
        if (printInodes) erg += "{ ";
        for (TokenAST node2 = node;
             node2 != null;
             node2 = (TokenAST)node2.getNextSibling())
          {
            erg += traverse(node2, printInodes);
          }
        if (printInodes) { erg += " }"; }
      }
    return erg;
  }


  //////////////////////////////////////////////////////////////////////////
  ///   INITIALISING   /////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  private void addBinop(String name, HasImports op1, HasImports op2,
                        HasImports res)
  {
    DummyMethod meth = new DummyMethod(name,baseScope);
    Object[] params = new Object[2];
    params[0] = op1;
    params[1] = op2;
    meth.setParameters(params);
    meth.setType(res);
    baseScope.add(meth);
  }

  private void init()
  {
    // define the predefined types
    // treat them as being an inheritance hierarchy to make widening
    //   conversions automatic.
    pBoolean = new PrimitiveDef("boolean", baseScope);
    pDouble  = new PrimitiveDef("double",  baseScope);
    pFloat   = new PrimitiveDef("float",   baseScope);
    pLong    = new PrimitiveDef("long",    baseScope);
    pInt     = new PrimitiveDef("int",     baseScope);
    pShort   = new PrimitiveDef("short",   baseScope);
    pByte    = new PrimitiveDef("byte",    baseScope);
    pChar    = new PrimitiveDef("char",    baseScope);
    pVoid    = new PrimitiveDef("void",    baseScope);

    anyType  = new DummyClass();
    anyObjectType = new DummyClass();

    //pBoolean.setSuperClass(jlObject);
    //pDouble.setSuperClass(jlObject);

    pFloat.setSuperClass(pDouble);

    pLong.setSuperClass(pFloat);

    pInt.setSuperClass(pLong);

    pShort.setSuperClass(pInt);

    pByte.setSuperClass(pShort);

    pChar.setSuperClass(pInt);

    //pVoid.setSuperClass(jlObject);
    // define BinOps as "normal" Methods in the baseScope.
    addBinop("+", pInt, pInt, pInt);
    addBinop("+", pLong, pLong, pLong);
    addBinop("+", pFloat, pFloat, pFloat);
    addBinop("+", pDouble, pDouble, pDouble);
    HasImports string = loadClass("java.lang.String");
    if (string != null) addStringOperators(string);

    addBinop("-", pInt, pInt, pInt);
    addBinop("-", pLong, pLong, pLong);
    addBinop("-", pFloat, pFloat, pFloat);
    addBinop("-", pDouble, pDouble, pDouble);
    addBinop("*", pInt, pInt, pInt);
    addBinop("*", pLong, pLong, pLong);
    addBinop("*", pFloat, pFloat, pFloat);
    addBinop("*", pDouble, pDouble, pDouble);
    addBinop("/", pInt, pInt, pInt);
    addBinop("/", pLong, pLong, pLong);
    addBinop("/", pFloat, pFloat, pFloat);
    addBinop("/", pDouble, pDouble, pDouble);
    addBinop("%", pInt, pInt, pInt);
    addBinop("%", pLong, pLong, pLong);
    addBinop("%", pFloat, pFloat, pFloat);
    addBinop("%", pDouble, pDouble, pDouble);
    addBinop("&", pInt, pInt, pInt);
    addBinop("&", pLong, pLong, pLong);
    addBinop("&", pBoolean, pBoolean, pBoolean);
    addBinop("|", pInt, pInt, pInt);
    addBinop("|", pLong, pLong, pLong);
    addBinop("|", pBoolean, pBoolean, pBoolean);
    addBinop("^", pInt, pInt, pInt);
    addBinop("^", pLong, pLong, pLong);
    addBinop("^", pBoolean, pBoolean, pBoolean);
    addBinop("<<", pInt, pInt, pInt);
    addBinop("<<", pLong, pInt, pLong);
    addBinop(">>", pInt, pInt, pInt);
    addBinop(">>", pLong, pInt, pLong);
    addBinop(">>>", pInt, pInt, pInt);
    addBinop(">>>", pLong, pInt, pLong);
    addBinop("<<", pInt, pLong, pInt);
    addBinop("<<", pLong, pLong, pLong);
    addBinop(">>", pInt, pLong, pInt);
    addBinop(">>", pLong, pLong, pLong);
    addBinop(">>>", pInt, pLong, pInt);
    addBinop(">>>", pLong, pLong, pLong);

    //         addBinop("<", pInt, pInt, pBoolean);
    //         addBinop("<", pLong, pLong, pBoolean);
    //         addBinop("<", pFloat, pFloat, pBoolean,);
    //         addBinop("<", pDouble, pDouble, pBoolean);

    //         addBinop(">", pInt, pInt, pBoolean);
    //         addBinop(">", pLong, pLong, pBoolean);
    //         addBinop(">", pFloat, pFloat, pBoolean);
    //         addBinop(">", pDouble, pDouble, pBoolean);

    //         addBinop("<=", pInt, pInt, pBoolean);
    //         addBinop("<=", pLong, pLong, pBoolean);
    //         addBinop("<=", pFloat, pFloat, pBoolean);
    //         addBinop("<=", pDouble, pDouble, pBoolean);

    //         addBinop(">=", pInt, pInt, pBoolean);
    //         addBinop(">=", pLong, pLong, pBoolean);
    //         addBinop(">=", pFloat, pFloat, pBoolean);
    //         addBinop(">=", pDouble, pDouble, pBoolean);

    //         addBinop("==", pInt, pInt, pBoolean);
    //         addBinop("==", pLong, pLong, pBoolean);
    //         addBinop("==", pFloat, pFloat, pBoolean);
    //         addBinop("==", pDouble, pDouble, pBoolean);
    //         addBinop("==", pBoolean, pBoolean, pBoolean);
    //         addBinop("==", anyObjectType, anyObjectType, pBoolean);

    //         addBinop("!=", pInt, pInt, pBoolean);
    //         addBinop("!=", pLong, pLong, pBoolean);
    //         addBinop("!=", pFloat, pFloat, pBoolean);
    //         addBinop("!=", pDouble, pDouble, pBoolean);
    //         addBinop("!=", pBoolean, pBoolean, pBoolean);
    //         addBinop("!=", anyObjectType, anyObjectType, pBoolean);

    //         addBinop("&&", pBoolean, pBoolean, pBoolean);
    //         addBinop("||", pBoolean, pBoolean, pBoolean);
  }
}
