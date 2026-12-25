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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** This class represents all modifiers relevant for the symboltable:
 ** - static
 ** - visibility: public/private/protected/package
 */
public class Modifiers implements java.io.Serializable, Constants
{
  /** The modifers are coded into an integer variable */
  private int modifier;

  public Modifiers() { this(MOD_DEFAULT); }
  public Modifiers(int modifier) { this.modifier = modifier; }

  /** This contructor is used by the DummyClass class */
  public Modifiers(Class<?> cl)
  {
    int mods = cl.getModifiers();
    if (Modifier.isStatic(mods))    { setModifier(MOD_STATIC); }
    if (Modifier.isProtected(mods)) { setModifier(MOD_PROTECTED); }
    if (Modifier.isPrivate(mods))   { setModifier(MOD_PRIVATE); }
    if (Modifier.isPublic(mods))    { setModifier(MOD_PUBLIC); }
  }

  /** This contructor is used by the DummyVariable class */
  public Modifiers(Field field)
  {
    int mods = field.getModifiers();
    if (Modifier.isStatic(mods))    { setModifier(MOD_STATIC); }
    if (Modifier.isProtected(mods)) { setModifier(MOD_PROTECTED); }
    if (Modifier.isPrivate(mods))   { setModifier(MOD_PRIVATE); }
    if (Modifier.isPublic(mods))    { setModifier(MOD_PUBLIC); }
  }

  /** This contructor is used by the DummyMethod class */
  public Modifiers(Method method)
  {
    int mods = method.getModifiers();
    if (Modifier.isStatic(mods))    { setModifier(MOD_STATIC); }
    if (Modifier.isProtected(mods)) { setModifier(MOD_PROTECTED); }
    if (Modifier.isPrivate(mods))   { setModifier(MOD_PRIVATE); }
    if (Modifier.isPublic(mods))    { setModifier(MOD_PUBLIC); }
  }

  /** The method does not clear any other modifier when setting the new one.
   ** so the modifiers may become "private" and "public" at the same time for
   ** example.  */
  public void setModifier(int modifier) { this.modifier |= modifier; }

  /** Is the definition declared private? */
  public boolean isPrivate() { return ((modifier & MOD_PRIVATE) != 0); }

  /** Is the definition declared protected? */
  public boolean isProtected() { return ((modifier & MOD_PROTECTED) != 0); }

  /** Is the definition declared public? */
  public boolean isPublic() { return ((modifier & MOD_PUBLIC) != 0); }

  /** Is the definition declared static? */
  public boolean isStatic() { return ((modifier & MOD_STATIC) != 0); }

  /** Is the definition declared final? */
  public boolean isFinal() { return ((modifier & MOD_FINAL) != 0); }

  public String toString()
  {
    return ((isFinal() ? "final ":"") +
            (isStatic() ? "static ":"") +
            (isPrivate() ? "private" :
             (isPublic() ? "public" :
              (isProtected() ? "protected" : "default"))));
  }
}
