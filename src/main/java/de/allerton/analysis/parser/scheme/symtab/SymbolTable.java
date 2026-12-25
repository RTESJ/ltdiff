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

package de.allerton.analysis.parser.scheme.symtab;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;

import de.allerton.analysis.parser.Block;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.VersionEntry;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.suffix.Atom;

public class SymbolTable extends de.allerton.analysis.parser.SymbolTable
  implements Serializable
{
  /** This is the root of the scope hierarchie. */
  private Scope topLevel;

  /** The "scopes" stack is used during parsing and resolving. On the top is
   ** always the scope that is beeing processed. The top level scope is at
   ** the bottom. */
  private ArrayDeque<Scope> scopes;

  private TokenAST root;

  public SymbolTable(File file, VersionSet versionSet)
  {
    setVersionSet(versionSet);
    setFile(file);

    topLevel = new Scope(null, null);
    topLevel.setTopLevel();
    scopes = new ArrayDeque<>();
    pushScope(topLevel);
  }

  //////////////////////////////////////////////////////////////////////////
  // Access Routines ///////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public void setRoot(TokenAST root) { this.root = root; }
  public TokenAST getRoot() { return root; }

  public void saveSummary() {}

  //////////////////////////////////////////////////////////////////////////
  // Creating a Reference //////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  protected de.allerton.analysis.parser.Reference
    createReference(Atom atom)
  {
    return new Reference(atom);
  }

  //////////////////////////////////////////////////////////////////////////
  // Parser Interface //////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** After a syntax error, a rule may go on without the name it lacks. */
  public void defineVariable(Atom atom)
  {
    if (atom == null) return;
    Variable var = new Variable(atom, currentScope(), getFile());
    //var.addReference(getRef(atom));
    currentScope().add(var);
    saveDefinition(atom, var);
  }

  public void defineBlock(Block block) { saveBlock(block); }

  public void pushScope(Atom atom)
  {
    Scope scope = new Scope(atom, currentScope());
    currentScope().add(scope);
    pushScope(scope);
  }

  public void reference(Atom atom)
  {
    if (atom == null) return;
    Reference ref = (Reference)getRef(atom);
    currentScope().addUnresolved(ref);
  }

  public void popScope(Atom end)
  {
    currentScope().setEnd(end);
    popScope();
  }

  //////////////////////////////////////////////////////////////////////////
  // Resolving /////////////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public void resolve()
  {
    //System.err.println(">>>>>>>>>> Saving <<<<<<<<<<");
    //printFullScope(topLevel, false, "");

    //Check, if we need to create a summary file:
    VersionEntry version;
    if (getVersionSet() != null &&
        (version = getVersionSet().getEntry(getFile())) != null)
      {
        save(version.getSummary());
      }

    resolveReferences(topLevel);

    // if (versionSet != null &&
    //     (version = versionSet.getEntry(currentFile)) != null)
    //   {
    //     System.err.println(">>>>>>>>>> Loading <<<<<<<<<<");
    //     printFullScope(load(version.getSummary()), false, "");
    //   }

    //System.err.println("************ PURE ********************************");
    calculatePureRefs();
  }

  public Variable lookup(Reference ref)
  {
    Scope scope = currentScope();
    for (; scope != null; scope = scope.getParentScope())
      {
        Variable var = scope.getDefinitions().get(ref.getName());
        if (var != null)
          {
            var.addReference(ref);
            return var;
          }
      }
    return null;
  }

  private void resolveReferences(Scope scope)
  {
    scope.resolveReferences(this);

    ArrayList<Scope> scopes = scope.getScopes();
    if (scopes != null)
      for (int i=0, l=scopes.size(); i<l; i++)
        {
          Scope newScope = scopes.get(i);
          pushScope(newScope);
          resolveReferences(newScope);
          popScope();
        }
  }

  // for testing...
  private void printFullScope(Scope scope, boolean printRefs, String space)
  {
    System.err.println(space+">>>>");
    for (Variable variable : scope.getDefinitions().values())
      {
        System.err.println(space+variable);
      }
    if (printRefs)
      {
        System.err.print(scope.getUnresolvedText(space));
      }
    if (scope.getScopes() != null)
      {
        for (Scope inner : scope.getScopes())
          {
            printFullScope(inner, printRefs, space+"   ");
          }
      }
    System.err.println(space+"<<<<");
  }

  //////////////////////////////////////////////////////////////////////////
  // Pure References ///////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  private void calculatePureRefs()
  {
    PureFunctions functions = new PureFunctions();
    // int i = 0;
    do
      {
        //System.err.println("ITERATION "+(i++)+"\n");
        functions.resetChangedFlag();
        calculatePureRefs(root, functions);
      }
    while(functions.hasChanged());
  }

  private void calculatePureRefs(TokenAST ast, PureFunctions functions)
  {
    int pureReference = -2;
    // -2 = function-name not yet found
    // -1 = function-name found, but no idea what it is/does
    // 0 = function found; it has no side-effects
    // 1 = function found; side-effect on first parameter
    int i = 0;
    for (TokenAST tmp = ast; tmp != null;
         tmp = (TokenAST)tmp.getNextSibling(), i++)
      {
        if (tmp.getFirstChild() != null )
          {
            calculatePureRefs((TokenAST)tmp.getFirstChild(), functions);
          }
        else if (pureReference == -2 & i == 1)
          {
            Reference ref = (Reference)lookupRef(tmp);
            pureReference = functions.hasSideEffect(tmp.getText());
            if (ref != null) {
              ref.setPureReference(pureReference==0 || pureReference==1);
            }
          }
        else
          {
            Reference ref = (Reference)lookupRef(tmp);
            if (ref == null)
              {
                functions.removeFunction(tmp.getText());
              }
            else if (pureReference == 0 || (pureReference == 1 && i != 2))
              {
                ref.setPureReference(true);
              }
            else
              {
                ref.setPureReference(false);
                functions.removeFunction(ref.getName());
              }
          }
      }
  }

  //////////////////////////////////////////////////////////////////////////
  // Scope Handling ////////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  Scope pushScope(Scope scope)
  {
    scopes.push(scope);
    return scope;
  }

  public void popScope() { Scope scope = scopes.pop(); }

  public Scope currentScope()
  {
    return (scopes.isEmpty() ? null : scopes.peek());
  }

  //////////////////////////////////////////////////////////////////////////
  // Summary Handling //////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  void save(File file)
  {
    try
      {
        topLevel.setSaveSummary(true);
        ObjectOutputStream p =
          new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)));
        p.writeObject(topLevel);
        p.flush();
        p.close();
      }
    catch (IOException e)
      {
        System.err.println("Error writing file: "+file.toString());
        System.err.println(e.toString());
        e.printStackTrace(System.err);
      }
    finally { topLevel.setSaveSummary(false); }
  }

  Scope load(File file)
  {
    Scope erg = null;
    try
      {
        ObjectInputStream p =
          new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)));
        erg = (Scope)p.readObject();
        p.close();
      }
    catch (Exception e)
      {
        System.err.println("Error reading file: " + file.toString());
        System.err.println(e.toString());
      }
    return erg;
  }
}

class PureFunctions
{
  // NO SIDE EFFECTS:
  private static String[] noSideEffectArray =
  {
    "*", "+", "-", "/", "<", "<=", "=", "=>", ">", ">=", "abs", "acos",
    "and", "and", "angle", "append", "apply", "asin", "assoc", "assq",
    "assv", "atan", "begin", "boolean?", "caar", "cadr", "car", "case",
    "case", "cdddar", "cddddr", "cdr", "ceiling", "char-alphabetic?",
    "char-ci<=?", "char-ci<?", "char-ci=?", "char-ci>=?", "char-ci>?",
    "char-downcase?", "char-integer", "char-lower-case?", "char-numeric?",
    "char-ready?", "char-upcase?", "char-upper-case?", "char-whitespace?",
    "char<=?", "char<?", "char=?", "char>=?", "char>?", "char?", "complex?",
    "cond", "cons", "cos", "current-input-port", "current-output-port",
    "delay", "denominator", "display", "else", "eof-object?", "eq?",
    "equal?", "eqv?", "even?", "exact->inexact", "exact?", "exp", "expt",
    "floor", "for-each", "gcd", "if", "imag-part", "inexact->exact",
    "inexact?", "input-port?", "integer->char", "integer?", "lcm", "length",
    "list", "list->string", "list->vector", "list-ref", "list-tail", "list?",
    "log", "magnitude", "make-polar", "make-rectangular", "make-string",
    "make-vector", "map", "max", "member", "memq", "memv", "min", "modulo",
    "negative?", "null?", "number->string", "number?", "numerator", "odd?",
    "or", "or", "output-port?", "pair?", "port?", "positive?", "procedure?",
    "quasiquote", "quote", "quotient", "rational?", "rationalize",
    "real-part", "real?", "remainder", "reverse", "round", "sin", "sqrt",
    "string", "string->list", "string->number", "string->symbol",
    "string-append", "string-ci<=?", "string-ci<?", "string-ci=?",
    "string-ci>=?", "string-ci>?", "string-copy", "string-length",
    "string-ref", "string<=?", "string<?", "string=?", "string>=?",
    "string>?", "string?", "substring", "symbol->string", "symbol?", "tan",
    "truncate", "unquote", "unquote-splicing", "values", "vector",
    "vector->list", "vector-length", "vector-ref", "vector?", "zero?"
  };

  // SIDE EFFECT ON FIRST PARAMETER:
  private static String[] sideEffectArray =
  {
    "do", "set!", "set-car!", "set-cdr!", "string-fill!",
    "string-set!", "vector-fill!", "vector-set!"
  };  /*"define",*/

  private HashSet<String> noSideEffect, sideEffect;
  private boolean changed = false;

  public PureFunctions()
  {
    noSideEffect = new HashSet<>(noSideEffectArray.length);
    for (int i = noSideEffectArray.length - 1; i >= 0; i--)
      {
        noSideEffect.add(noSideEffectArray[i]);
      }
    sideEffect = new HashSet<>(sideEffectArray.length);
    for (int i=sideEffectArray.length - 1; i >= 0; i--)
      {
        sideEffect.add(sideEffectArray[i]);
      }
  }

  /** @returns:
   ** 0 = no side effect
   ** 1 = side effect on first parameter
   ** -1 = no information about this function
   */
  public int hasSideEffect(String function)
  {
    if (noSideEffect.contains(function))    { return 0; }
    else if (sideEffect.contains(function)) { return 1; }
    else                                    { return -1; }
  }

  public boolean hasChanged() { return changed; }
  public void resetChangedFlag() { changed=false; }

  public void removeFunction(String function)
  {
    boolean change = false;
    change = noSideEffect.remove(function) || change;
    change = sideEffect.remove(function) || change;
    //if (change) System.err.println("REMOVED: "+function);
    changed = changed || change;
  }

  //  UNKNOWN SIDE EFFECTS:
  //  call
  //  call-with-current-continuation
  //  call-with-input-file
  //  call-with-output-file
  //  call-with-values
  //  catch
  //  cc
  //  close-input-port
  //  close-output-port
  //  define-syntax
  //  dynamic-wind
  //  eval
  //  force
  //  lambda
  //  let
  //  let*
  //  let-syntax
  //  letrec
  //  letrec-syntax
  //  load
  //  newline
  //  null-environment
  //  open-input-file
  //  open-output-file
  //  peek-char
  //  read
  //  read-char
  //  scheme-report-environment
  //  syntax-rules
  //  transcript-off
  //  transcript-on
  //  with-input-from-file
  //  with-output-to-file
  //  write
  //  write-char
}
