/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 1997--2009 by James J. Hunt                                *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/

/**
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/ForkUpdate.java.rca $
 * $Revision: 1.14 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:06:13 2009 $
 * $State: Released $
 */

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
