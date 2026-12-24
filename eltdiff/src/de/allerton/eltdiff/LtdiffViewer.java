package de.allerton.eltdiff;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

import org.eclipse.compare.CompareConfiguration;
import org.eclipse.compare.IStreamContentAccessor;
import org.eclipse.compare.ITypedElement;
import org.eclipse.compare.structuremergeviewer.ICompareInput;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.ILog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.awt.SWT_AWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import de.allerton.analysis.language.Language;
import de.allerton.ltdiff.Differencer;

/**
 * The ltdiff comparison in the compare editor: the Swing panel of an
 * ltdiff tab, embedded in an SWT composite through the SWT_AWT bridge.
 *
 * ltdiff parses files, so the two sides of the input are written to a
 * temporary directory under their own names, which also tell ltdiff the
 * language.  The viewer only shows the difference: it neither edits nor
 * saves, and it ignores the ancestor of a three-way comparison.
 *
 * Swing runs on its own thread, so the panel is made and fed there.  The
 * thread's context class loader is that of this bundle meanwhile, and the
 * threads that ltdiff starts to compute a difference inherit it, so that
 * Drools, which finds the renamings, finds its classes in ltdiff.jar.
 */
public class LtdiffViewer extends Viewer
{
  private final Composite _control;
  private final Frame _frame;

  /** The panel, used only on the Swing thread. */
  private Differencer _panel;

  private Object _input;

  /** The directory of the files of the shown input, or null. */
  private Path _directory;

  public LtdiffViewer(Composite parent, CompareConfiguration configuration)
  {
    _control = new Composite(parent, SWT.EMBEDDED | SWT.NO_BACKGROUND);
    _frame = SWT_AWT.new_Frame(_control);  // disposed with _control
    _control.addDisposeListener(event -> deleteFiles());
    onSwing(() ->
      {
        _panel = new Differencer();
        _frame.setLayout(new BorderLayout());
        _frame.add(_panel, BorderLayout.CENTER);
        _frame.validate();
      });
  }

  public Control getControl() { return _control; }

  public Object getInput() { return _input; }

  public void setInput(Object input)
  {
    _input = input;
    refresh();
  }

  /** Writes the sides of the input again and compares them anew. */
  public void refresh()
  {
    if (!(_input instanceof ICompareInput)) return;
    ICompareInput input = (ICompareInput)_input;
    try
      {
        deleteFiles();
        _directory = Files.createTempDirectory("eltdiff");
        String name = nameOf(input.getLeft(), nameOf(input.getRight(), "file"));
        File left = write(input.getLeft(), _directory.resolve("left"), name);
        File right = write(input.getRight(), _directory.resolve("right"), name);
        String language = Language.nameFor(left, right);
        onSwing(() -> _panel.showDifference(language, left, right));
      }
    catch (IOException | CoreException failed)
      {
        ILog.of(LtdiffViewer.class).error("ltdiff cannot compare " +
                                          input.getName(), failed);
      }
  }

  /** Selections are not supported: the panel keeps its own. */
  public ISelection getSelection() { return StructuredSelection.EMPTY; }

  public void setSelection(ISelection selection, boolean reveal) {}

  /**
   * The name of element, without any directory, or otherwise when there
   * is no element, as for a file that only one side has.
   */
  private static String nameOf(ITypedElement element, String otherwise)
  {
    if (element == null || element.getName() == null) return otherwise;
    String name = element.getName();
    return name.substring(Math.max(name.lastIndexOf('/'),
                                   name.lastIndexOf('\\')) + 1);
  }

  /**
   * Writes the content of element, or nothing for a side without one, to
   * a file called name in directory.
   */
  private static File write(ITypedElement element, Path directory,
                            String name)
    throws IOException, CoreException
  {
    Files.createDirectories(directory);
    Path file = directory.resolve(name);
    InputStream content = (element instanceof IStreamContentAccessor) ?
      ((IStreamContentAccessor)element).getContents() : null;
    if (content == null) Files.createFile(file);
    else
      try (InputStream in = content)
        {
          Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
        }
    return file.toFile();
  }

  private void deleteFiles()
  {
    if (_directory == null) return;
    try (Stream<Path> paths = Files.walk(_directory))
      {
        paths.sorted(Comparator.reverseOrder()).forEach(path ->
          {
            try { Files.deleteIfExists(path); }
            catch (IOException ignored) {}
          });
      }
    catch (IOException ignored) {}
    _directory = null;
  }

  /** Runs action on the Swing thread with this bundle's class loader. */
  private static void onSwing(Runnable action)
  {
    EventQueue.invokeLater(() ->
      {
        Thread thread = Thread.currentThread();
        ClassLoader old = thread.getContextClassLoader();
        thread.setContextClassLoader(LtdiffViewer.class.getClassLoader());
        try { action.run(); }
        finally { thread.setContextClassLoader(old); }
      });
  }
}
