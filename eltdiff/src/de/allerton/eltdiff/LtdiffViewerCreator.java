package de.allerton.eltdiff;

import org.eclipse.compare.CompareConfiguration;
import org.eclipse.compare.IViewerCreator;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.widgets.Composite;

/**
 * Makes the ltdiff viewer for the compare editor, which plugin.xml offers
 * as a content merge viewer for the files ltdiff parses.
 */
public class LtdiffViewerCreator implements IViewerCreator
{
  public Viewer createViewer(Composite parent,
                             CompareConfiguration configuration)
  {
    return new LtdiffViewer(parent, configuration);
  }
}
