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

package de.allerton.ltdiff.util;

import javax.swing.SwingUtilities;

/**
 * This is an abstract class to subclass for performing GUI-related work
 * in a dedicated thread.
 */

abstract public class ForkUpdate
{
  protected Worker _worker;

  /**
   * Compute the value to be displayed by the <code>Updater</code> class.
   */
  public abstract Object calculate();

  /**
   * Called on the event dispatching thread (not on the worker thread)
   * after the <code>calculate</code> method has returned.
   */
  public void update(Object value) {}

  /**
   * Start a thread that will call the <code>calculate</code> method
   * and then exit.
   */
  public ForkUpdate() { _worker = new Worker(); }

  public void start()
  {
    if (_worker != null)
      {
        Thread thread = new Thread(_worker);
        thread.setPriority(thread.getPriority() - 1);
        thread.start();
      }
  }

  protected class Worker implements Runnable
  {
    public void run()
    {
      Object result = null;

      try { synchronized(ForkUpdate.this) { result = calculate(); } }
      finally { SwingUtilities.invokeLater(new Updater(result)); }
    }
  }

  protected class Updater implements Runnable
  {
    final private Object _value;

    public Updater(Object value) { _value = value; }

    public void run() { update(_value); }
  }
}
