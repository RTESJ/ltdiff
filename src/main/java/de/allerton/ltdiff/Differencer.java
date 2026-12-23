/************************************************************************
 *                                                                      *
 * This file is part of the RCE widget package,                         *
 * but is properly part of James J. Hunt's Doctoral thesis work.        *
 *                                                                      *
 *      Copyright © 1999--2009                                          *
 *      James J. Hunt                                                   *
 *      Neue Straße 33                                                  *
 *      D-76297 Stutensee, Germany                                      *
 *                                                                      *
 * Any use without the authors permission is prohibited.                *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/Differencer.java.rca $
 * $Revision: 1.35 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:34 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyVetoException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.TreeSet;
import java.util.concurrent.Semaphore;
import java.util.stream.Stream;

import javax.accessibility.AccessibleText;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.Caret;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;

import de.allerton.analysis.difference.DifferencerEngine;
import de.allerton.analysis.parser.SyntaxError;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.suffix.Difference;
import de.allerton.ltdiff.Configuration.Highlight;
import de.allerton.ltdiff.compare.DifferenceMapper;
import de.allerton.ltdiff.compare.DifferencePanel;
import de.allerton.ltdiff.compare.LineDifferenceBar;
import de.allerton.ltdiff.compare.LineRangeBar;
import de.allerton.ltdiff.util.Constrain;
import de.allerton.ltdiff.util.ForkUpdate;

/**
 * NOTE: Differencer should implement Externalizable for explicit 
 * serialization of the bean when versioning and serialization functionality 
 * is needed.
 *
 * @author James J. Hunt
 */
public class Differencer extends DifferencePanel
{
  private static ResourceBundle _bundle;
  static
  {
    String name = "de.allerton.ltdiff.Resources";
    Locale locale = Locale.getDefault();
    try
      {
        _bundle = ResourceBundle.getBundle(name, locale);
      }
    catch (MissingResourceException mre)
      {
        System.err.println(mre);
        System.err.println("No " + name.replace('.', File.separatorChar) +
                           ".properties!");
      }
  }

  private DifferencerEngine _differencer;

  /** This is the left text area which displays the base version */
  protected MarkedTextArea _base;

  /** This is the right text area which displays the changed version */
  protected MarkedTextArea _variant;

  /** This structure shows the correlation between the two text areas. */
  protected LineDifferenceBar _bar;

  /** This is the font used for text display. */
  protected FontMetrics _metrics;

  /** The DifferenceMapper is a map between positions in the two files. */
  protected DifferenceMapper _mapper;

  /** This is the painter for coloring deleted text. */
  private Painter _delete_painter = new Painter();

  /** This is the painter for coloring inserted text. */
  private Painter _insert_painter = new Painter();

  /** This is the painter for coloring copied text. */
  private Painter _copy_painter = new Painter();

  /** This is the painter for coloring text that was copied more than once. */
  private Painter _multiple_copy_painter = new Painter();

  /** This is the painter for coloring identifiers that where renamed. */
  private Painter _rename_painter = new Painter();

  /** This is the painter for coloring identifiers that where renamed. */
  private Painter _rename_insert_painter = new Painter();

  /** This is the painter for coloring unchanged text. */
  private Painter _up_sequence_painter = new Painter();

  private String _language = null;
  private File _left;
  private File _right;
  private boolean _do_renaming;

  /** The name shown on the tab instead of the file names, or null. */
  private String _title;

  /**
   * The kinds of change counted for each side: text only in the variant,
   * text replaced, moved or renamed, and text only in the base.
   */
  private static final int ADDED = 0;
  private static final int CHANGED = 1;
  private static final int DELETED = 2;

  /** A change in one of the texts: its kind and where it is. */
  private static class Change
  {
    int start;
    int end;
    int kind;

    Change(int start, int end, int kind)
    {
      this.start = start;
      this.end = end;
      this.kind = kind;
    }
  }

  /**
   *  Constructor
   */
  public Differencer()
  {
    super();
    setBorder(BorderFactory.createEtchedBorder());
    setLayout(new GridBagLayout());

    // create the embedded JTextArea
    Font font = new Font("Courier", Font.PLAIN, 12);
    _base = new MarkedTextArea(0, font);
    _variant = new MarkedTextArea(2, font);
    _bar = new LineDifferenceBar();
    new Constrain(this, _bar, 1, 1, 1, 1,
                  GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                  0, 1.0, 2, 2, 2, 2);
    // Between the headers, just above the bar: reloads this pair only.
    new Constrain(this,
                  smallButton(label("action.reload_pair", "Reload this pair"),
                              "images/reload.gif",
                              event -> showDifference()),
                  1, 0, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.SOUTH,
                  0, 0, 2, 2, 2, 2);
    _metrics = getFontMetrics(font);

    _bar.getLeft().addMouseListener(new ClickListener(_bar, _base));
    _bar.getRight().addMouseListener(new ClickListener(_bar, _variant));

    setForeground(Color.black);
    setBackground(Color.gray);
    setRenameInsertColor(Color.blue);
    applyColors();
  }

  /**
   * Takes the highlight colors from the configuration, and shows the
   * difference with them, if there is one.
   */
  void applyColors()
  {
    Configuration configuration = Configuration.get();
    setInsertColor(configuration.getColor(Highlight.ADD));
    setDeleteColor(configuration.getColor(Highlight.DELETE));
    setCopyColor(configuration.getColor(Highlight.MOVE));
    setMultipleCopyColor(configuration.getColor(Highlight.COPY));
    setRenameColor(configuration.getColor(Highlight.RENAME));
    setUpSequenceColor(configuration.getColor(Highlight.UNCHANGED));
    if (_mapper != null) _bar.display(_mapper);  // the bar keeps its colors
  }

  /**
   * This in an internal routine for recalculating and then displaying
   * the difference between two files.  It is only activated when both
   * files have been loaded and the language has been set.  Calculation
   * is done in a separate thread.
   */
  public void showDifference(String language, File left, File right)
  {
    showDifference(language, left, right, false);
  }

  public synchronized void showDifference(String language,
                                          File left, File right,
                                          boolean do_renaming)
  {
    _language = language;
    _left = left;
    _right = right;
    _do_renaming = do_renaming;
    updateTitle();
    showDifference();
  }

  /** Lets the window show the new title of this comparison. */
  private void updateTitle()
  {
    DiffWindow window =
      (DiffWindow)SwingUtilities.getAncestorOfClass(DiffWindow.class, this);
    if (window != null) window.titleChanged(this);
  }

  /** The title for the tab: _title, or else the names of the files. */
  public String getTabTitle()
  {
    if (_title != null && !_title.isEmpty()) return _title;
    if (_left == null || _right == null) return "ltdiff";
    String left = _left.getName(), right = _right.getName();
    return left.equals(right) ? left : left + " ↔ " + right;
  }

  /** The tooltip for the tab: the paths of the compared files. */
  public String getTabTip()
  {
    if (_left == null || _right == null) return null;
    return _left.getPath() + " ↔ " + _right.getPath();
  }

  /** Reads both files again and shows their difference anew. */
  public synchronized void showDifference()
  {
    if (_left == null || _right == null) return;  // nothing to compare yet
    try
      {
        _base.load(_left);
        _variant.load(_right);
        _bar.initialize(_base, _variant);
        new ComputeLocalDifference(_language, _left, _right, _do_renaming);
      }
    catch (FileNotFoundException no_file) { System.err.println(no_file); }
    catch (Exception io) { io.printStackTrace(System.err); }
  }

  void display(DifferenceMapper mapper)
  {
    if (mapper != null)
      {
        _mapper = mapper;
        _bar.display(_mapper);

        _base.initialize_highlighter(_mapper.getBaseRanges(), _delete_painter,
                                     DELETED);
        _variant.initialize_highlighter(_mapper.getVariantRanges(),
                                          _insert_painter, ADDED);
        pairReplacements();
        _base.showChanges();
        _variant.showChanges();
        repaint();
      }
    else
      {
        _base.showChanges("");
        _variant.showChanges("");
      }
  }

  /**
   * A deletion in the base and an insertion in the variant at the same
   * place, apart from white space, are one change: both count as changed.
   */
  private void pairReplacements()
  {
    String base = _base.getText();
    String variant = _variant.getText();

    for (Change deleted : _base._changes)
      if (deleted.kind == DELETED)
        {
          int position = _mapper.baseToVariant(deleted.start);
          Change added = changeAt(_variant._changes, ADDED, position, variant);
          if (added != null)
            {
              deleted.kind = CHANGED;
              added.kind = CHANGED;
            }
        }
    // The mapping need not be symmetric, so look from the variant too.
    for (Change added : _variant._changes)
      if (added.kind == ADDED)
        {
          int position = _mapper.variantToBase(added.start);
          Change deleted = changeAt(_base._changes, DELETED, position, base);
          if (deleted != null)
            {
              deleted.kind = CHANGED;
              added.kind = CHANGED;
            }
        }
  }

  /**
   * The change of the given kind at position in text, or separated from it
   * only by white space; null if there is none.
   */
  private static Change changeAt(List<Change> changes, int kind,
                                 int position, String text)
  {
    for (Change change : changes)
      if (change.kind == kind &&
          (change.start <= position && position <= change.end ||
           isBlank(text, Math.min(position, change.start),
                   Math.max(position, change.start))))
        return change;
    return null;
  }

  /** Whether text has only white space from start to end. */
  private static boolean isBlank(String text, int start, int end)
  {
    for (int i = Math.max(start, 0); i < Math.min(end, text.length()); i++)
      if (!Character.isWhitespace(text.charAt(i))) return false;
    return true;
  }

  /**
   * Set the background color of the component.
   */
  public void setBackground(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setForeground(color);
    else if (!color.equals(getBackground()) ||
             !color.equals(_bar.getBackground()))
      {
        super.setBackground(color);
        _bar.setBackground(color);
        repaint();
      }
  }

  /**
   * Set the foreground color of the component.
   */
  public void setForeground(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setForeground(color);
    else if (!color.equals(getForeground()) ||
             !color.equals(_bar.getForeground()) ||
             !color.equals(_base.getForeground()) ||
             !color.equals(_variant.getForeground()))
      {
        super.setForeground(color);
        _bar.setForeground(color);
        _base.setForeground(color);
        _variant.setForeground(color);
        repaint();
      }
  }

  /**
   * Set the delete color of the component.
   */
  public void setDeleteColor(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setDeleteColor(color);
    else if (!color.equals(getDeleteColor()) ||
             !color.equals(_bar.getDeleteColor()) ||
             !color.equals(_delete_painter._color))
      {
        super.setDeleteColor(color);
        _bar.setDeleteColor(color);
        _delete_painter._color = color;
        repaint();
      }
  }

  /**
   * Set the insert color of the component.
   */
  public void setInsertColor(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setInsertColor(color);
    else if (!color.equals(getInsertColor()) ||
             !color.equals(_bar.getInsertColor()) ||
             !color.equals(_insert_painter._color))
      {
        super.setInsertColor(color);
        _bar.setInsertColor(color);
        _insert_painter._color = color;
        repaint();
      }
  }

  /**
   * Set the copy color of the component.
   */
  public void setCopyColor(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setCopyColor(color);
    else if (!color.equals(getCopyColor()) ||
             !color.equals(_bar.getCopyColor()) ||
             !color.equals(_copy_painter._color))
      {
        super.setCopyColor(color);
        _bar.setCopyColor(color);
        _copy_painter._color = color;
        repaint();
      }
  }

  /**
   * Set the copy color of the component.
   */
  public void setMultipleCopyColor(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setMultipleCopyColor(color);
    else if (!color.equals(getMultipleCopyColor()) ||
             !color.equals(_bar.getMultipleCopyColor()) ||
             !color.equals(_multiple_copy_painter._color))
      {
        super.setMultipleCopyColor(color);
        _bar.setMultipleCopyColor(color);
        _multiple_copy_painter._color = color;
        repaint();
      }
  }

  /**
   * Set the copy color of the component.
   */
  public void setRenameColor(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setRenameColor(color);
    else if (!color.equals(getRenameColor()) ||
             !color.equals(_bar.getRenameColor()) ||
             !color.equals(_rename_painter._color))
      {
        super.setRenameColor(color);
        _bar.setRenameColor(color);
        _rename_painter._color = color;
        repaint();
      }
  }

  /**
   * Set the copy color of the component.
   */
  public void setRenameInsertColor(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setRenameInsertColor(color);
    else if (!color.equals(getRenameInsertColor()) ||
             !color.equals(_bar.getRenameInsertColor()) ||
             !color.equals(_rename_insert_painter._color))
      {
        super.setRenameInsertColor(color);
        _bar.setRenameInsertColor(color);
        _rename_insert_painter._color = color;
        repaint();
      }
  }

  /**
   * Set the up sequence color of the component. This is a bound and 
   * constrained property.
   */
  public void setUpSequenceColor(Color color)
  {
    if (color == null);
    else if (_bar == null) super.setUpSequenceColor(color);
    else if (!color.equals(getUpSequenceColor()) ||
             !color.equals(_base.getBackground()) ||
             !color.equals(_variant.getBackground()) ||
             !color.equals(_bar.getUpSequenceColor()) ||
             !color.equals(_up_sequence_painter._color))
      {
        super.setUpSequenceColor(color);
        _bar.setUpSequenceColor(color);
        _base.setBackground(color);
        _variant.setBackground(color);
        _up_sequence_painter._color = color;
        repaint();
      }
  }

  /**
   * Set the language for the differencing engine.
   */
  public void setLanguage(String language)
  {
    String old = getLanguage();
    try
      {
        // Report vetoable property update to registered listeners.
        fireVetoableChange("language", old, language);
        _language = language;
        // Report bound property update to registered listeners.
        firePropertyChange("language", old, language);
      }
    catch (PropertyVetoException e)
      {
        /* 
         * A listener rejected the property change so don't change the value
         * of the property.
         */
      }
  }

  /*
   * Access method for the language property
   */
  public String getLanguage() { return _language; }

  private File _base_file = null;

  /**
   * Set the base file name for the differencing engine.
   */
  public void setBase(File name)
  {
    File old = getBase();
    try
      {
        // Report vetoable property update to registered listeners.
        fireVetoableChange("base name", old, name);
        _base_file = name;
        _base.load(name);
        // Report bound property update to registered listeners.
        firePropertyChange("base name", old, name);
      }
    catch (FileNotFoundException fnf_e) {}
    catch (IOException io_e) {}
    catch (PropertyVetoException e)
      {
        /* 
         * A listener rejected the property change so don't change the value
         * of the property.
         */
      }
  }

  /*
   * Access method for the base file name property
   */
  public File getBase() { return _base_file; }

  private File _variant_file = null;

  /**
   * Set the variant file name for the differencing engine.
   */
  public void setVariant(File name)
  {
    File old = getVariant();
    try
      {
        // Report vetoable property update to registered listeners.
        fireVetoableChange("variant name", old, name);
        _variant_file = name;
        _variant.load(name);
        // Report bound property update to registered listeners.
        firePropertyChange("variant name", old, name);
      }
    catch (FileNotFoundException fnf_e) {}
    catch (IOException io_e) {}
    catch (PropertyVetoException e)
      {
        /* 
         * A listener rejected the property change so don't change the value
         * of the property.
         */
      }
  }

  /*
   * Access method for the variant file name property
   */
  public File getVariant() { return _variant_file; }

  /*
   * Implement minimum size method.
   */
  public Dimension getMinimumSize()
  {
    return new Dimension(10 * _metrics.getMaxAdvance() + 10,
                         4 * _metrics.getHeight() + 10);
  }

  /** How many columns of text each side shows at the preferred size. */
  private static final int COLUMNS = 80;

  /**
   * Room for both texts side by side, each as wide as paneWidth(), with
   * the bar between them, and the borders and gaps around them; the
   * headers do not count.  The height is more than any screen, so that
   * the window is as high as the screen allows.
   */
  public Dimension getPreferredSize()
  {
    GridBagLayout layout = (GridBagLayout)getLayout();
    Insets insets = getInsets();
    return new Dimension(insets.left + insets.right +
                         _bar.getPreferredSize().width +
                         horizontalGap(layout, _bar) +
                         2 * paneWidth() +
                         horizontalGap(layout, _base.getScroller()) +
                         horizontalGap(layout, _variant.getScroller()),
                         Short.MAX_VALUE);
  }

  /**
   * The preferred width of the scroll pane of either text, the same for
   * both: room for COLUMNS columns, whatever the lines are, and for the
   * vertical scroll bar.  Longer lines scroll.
   */
  private int paneWidth()
  {
    int width = 0;
    for (MarkedTextArea text : new MarkedTextArea[] { _base, _variant })
      {
        JScrollPane scroller = text.getScroller();
        Insets around = scroller.getInsets(), inside = text.getInsets();
        // A digit, as CSS's ch: in the logical Monospaced font that
        // stands in for a missing Courier, an m can be wider than the rest.
        width = Math.max(width,
                         COLUMNS * text.getFontMetrics(text.getFont()).charWidth('0') +
                         inside.left + inside.right + around.left + around.right +
                         scroller.getVerticalScrollBar().getPreferredSize().width);
      }
    return width;
  }

  /** The gaps that layout leaves at the left and right of component. */
  private static int horizontalGap(GridBagLayout layout, Component component)
  {
    Insets gap = layout.getConstraints(component).insets;
    return gap.left + gap.right;
  }

  class Painter implements Highlighter.HighlightPainter
  {
    protected Color _color = Color.lightGray;

    Painter() {}

    public void
    paint(Graphics target, int begin, int end, Shape area, JTextComponent text)
    {
      target.setColor(_color);
      begin = (begin > 0) ? begin : 0;

      Rectangle bounds = area.getBounds();
      AccessibleText content = (AccessibleText)text.getAccessibleContext();
      Rectangle first_box = content.getCharacterBounds(begin);
      Rectangle last_box = content.getCharacterBounds(end - 1);

      // should just be able to use box.width, but that is always 1!
      String last_char = content.getAtIndex(AccessibleText.CHARACTER, end - 1);

      if (end == 0);            // do nothing.
      else if (last_char == null) // This should never happen!!
        System.err.println("Bad end char " + (end - 1));
      else if (first_box.y == last_box.y)
        {
          int last_width = _metrics.charWidth(last_char.charAt(0));
          target.fillRect(first_box.x, first_box.y,
                          (last_box.x - first_box.x) + last_width,
                          first_box.height);
        }
      else
        {
          int last_width = _metrics.charWidth(last_char.charAt(0));
          int first_base = first_box.y + first_box.height;

          target.fillRect(first_box.x, first_box.y,
                          bounds.width - first_box.x, first_box.height);
          target.fillRect(bounds.x, last_box.y,
                          last_box.x + last_width, last_box.height);
          if (first_base < last_box.y)
            target.fillRect(bounds.x, first_base,
                            bounds.width, last_box.y - first_base);
        }
    }
  }

  protected class MarkedTextArea extends JTextArea
  {
    protected MapCaretListener _listener = new MapCaretListener();
    private JLabel _file_name = new JLabel(" ");
    private JLabel _revision_name = new JLabel(" ");
    private SearchBar _search;

    /** The changes in this text, in order. */
    private final List<Change> _changes = new ArrayList<>();

    /** The kind of the changes not in the other text: ADDED or DELETED. */
    private int _own_kind;

    /** The index of the change at the caret, or -1. */
    private int _current = -1;

    /** Counts the changes, and tells which one is at the caret. */
    private final JLabel _change_count = new JLabel(" ");

    /** The syntax errors of this text, in order. */
    private final List<SyntaxError> _errors = new ArrayList<>();

    /** Tells how many syntax errors there are; a click selects the next. */
    private final JLabel _error_count = new JLabel(" ");

    /**
     *  Constructor support method
     */

    protected MarkedTextArea(int x_pos, Font font)
    {
      super();
      setEditable(false);

      _own_kind = (x_pos == 0) ? DELETED : ADDED;
      addCaretListener(_listener);
      addCaretListener(event -> caretMoved());
      getCaret().setBlinkRate(0);
      getCaret().setVisible(true);

      // Both texts want the same width, so that they split the room evenly.
      JScrollPane scroller = new JScrollPane()
        {
          public Dimension getPreferredSize()
          {
            return new Dimension(paneWidth(), super.getPreferredSize().height);
          }
        };
      JViewport port = scroller.getViewport();
      JPanel header = new JPanel(new BorderLayout());
      JPanel names = new JPanel();

      names.add(_file_name);
      names.add(_revision_name);
      names.add(_error_count);
      _error_count.setForeground(new Color(0xB0, 0, 0));
      _error_count.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      _error_count.setVisible(false);
      _error_count.addMouseListener(new MouseAdapter()
        {
          public void mouseClicked(MouseEvent event) { gotoError(); }
        });
      _search = new SearchBar(this);
      header.add(headerRow(names), BorderLayout.CENTER);
      header.add(_search, BorderLayout.SOUTH);
      header.setBorder(new BevelBorder(BevelBorder.RAISED));
      new Constrain(Differencer.this, header, x_pos, 0, 1, 1,
                    GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                    1.0, 0);

      setFont(font);
      setBorder(new EmptyBorder(2, 2, 2, 2));
      port.add(this);

      Differencer.this.add(scroller);
      new Constrain(Differencer.this, scroller, x_pos, 1, 1, 1,
                    GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                    1.0, 1.0, 2, 2, 2, 2);
    }

    protected MapCaretListener getListener() { return _listener; }

    /** The scroll pane around this text. */
    JScrollPane getScroller()
    {
      return (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class,
                                                            this);
    }

    /**
     * The top row of the header: how many changes there are at the left,
     * names in the middle, and at the right the buttons for the previous
     * and the next change and for the search bar.
     */
    private JPanel headerRow(JPanel names)
    {
      JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
      buttons.add(smallButton(label("action.previous_change",
                                    "Previous change") + " (Alt+Up)",
                              "images/help_up.gif",
                              event -> gotoChange(false)));
      buttons.add(smallButton(label("action.next_change", "Next change") +
                              " (Alt+Down)",
                              "images/help_down.gif",
                              event -> gotoChange(true)));
      buttons.add(_search.getToggle());
      bind(this, KeyEvent.VK_UP, InputEvent.ALT_DOWN_MASK,
           "previous-change", event -> gotoChange(false));
      bind(this, KeyEvent.VK_DOWN, InputEvent.ALT_DOWN_MASK,
           "next-change", event -> gotoChange(true));

      _change_count.setBorder(new EmptyBorder(0, 6, 0, 0));
      _change_count.setToolTipText(label("label.changes_tip", null));

      JPanel row = new JPanel(new HeaderRow());
      row.add(_change_count);
      row.add(names);
      row.add(buttons);
      return row;
    }

    /**
     * Selects the next or previous change from the selection, wrapping
     * around the end of the text.
     */
    protected void gotoChange(boolean forward)
    {
      if (_changes.isEmpty()) return;
      int at = getSelectionStart();
      boolean nothing_selected = getSelectionEnd() == at;
      int index = -1;
      if (forward)
        {
          for (int i = 0; i < _changes.size() && index < 0; i++)
            {
              int start = _changes.get(i).start;
              if (start > at || nothing_selected && start == at) index = i;
            }
          if (index < 0) index = 0;
        }
      else
        {
          for (int i = _changes.size() - 1; i >= 0 && index < 0; i--)
            if (_changes.get(i).start < at) index = i;
          if (index < 0) index = _changes.size() - 1;
        }
      Change change = _changes.get(index);
      showSelection(change.start, change.end);
    }

    /** Shows which change is at the caret, if it moved to another one. */
    private void caretMoved()
    {
      int at = getSelectionStart();
      int index = -1;
      for (int i = 0; i < _changes.size() && index < 0; i++)
        {
          Change change = _changes.get(i);
          if (change.start <= at && at < change.end) index = i;
        }
      if (index != _current)
        {
          _current = index;
          showChanges();
        }
    }

    /**
     * Shows how many changes this text has: the base its changed and
     * deleted text, the variant its changed and added text.
     */
    protected void showChanges()
    {
      int[] count = new int[3];
      for (Change change : _changes) count[change.kind]++;

      String text = count[CHANGED] + " " + label("label.changed", "changed") +
        ", " + count[_own_kind] + " " +
        (_own_kind == ADDED ? label("label.added", "added")
                            : label("label.deleted", "deleted"));
      if (_current >= 0)
        text = (_current + 1) + "/" + _changes.size() + ":  " + text;
      _change_count.setText(text);
    }

    /**
     * Shows that the parser found errors in this text, if it did: around
     * them, the text is compared as tokens, without its structure.
     */
    protected void showErrors(List<SyntaxError> errors)
    {
      _errors.clear();
      if (errors != null) _errors.addAll(errors);
      int count = _errors.size();
      _error_count.setVisible(count > 0);
      if (count == 0) return;
      _error_count.setText("\u26A0 " + count + " " +
                           ((count == 1)
                            ? label("label.syntax_error", "syntax error")
                            : label("label.syntax_errors", "syntax errors")));
      StringBuilder tip = new StringBuilder("<html>");
      tip.append(html(label("label.syntax_errors_tip",
                            "Click to select the next one.")));
      for (int i = 0; i < Math.min(count, MAX_ERRORS_SHOWN); i++)
        tip.append("<br>").append(html(_errors.get(i).getMessage()));
      if (count > MAX_ERRORS_SHOWN) tip.append("<br>\u2026");
      _error_count.setToolTipText(tip.append("</html>").toString());
    }

    /** Selects where the next syntax error after the selection is. */
    protected void gotoError()
    {
      if (_errors.isEmpty()) return;
      int at = getSelectionStart();
      int length = getDocument().getLength();
      int first = -1, next = -1;
      for (SyntaxError error : _errors)
        {
          int position = errorPosition(error, length);
          if (first < 0 || position < first) first = position;
          if (position > at && (next < 0 || position < next)) next = position;
        }
      int start = (next < 0) ? first : next;
      showSelection(start, Math.min(start + 1, length));
    }

    /** Where error is in this text, which has length characters. */
    private int errorPosition(SyntaxError error, int length)
    {
      int position = error.getPosition();
      if (position < 0)
        try { position = getLineStartOffset(Math.max(0, error.getLine() - 1)); }
        catch (BadLocationException e) { position = 0; }
      return Math.max(0, Math.min(position, length));
    }

    /** Shows message instead of the changes, which are not known. */
    protected void showChanges(String message)
    {
      _changes.clear();
      _current = -1;
      _change_count.setText(message.isEmpty() ? " " : message);
    }

    /** Selects start to end, centering it vertically if it is not shown. */
    protected void showSelection(int start, int end)
    {
      try
        {
          Rectangle shown = modelToView2D(start).getBounds();
          Rectangle visible = getVisibleRect();
          if (!visible.contains(shown))
            scrollRectToVisible
              (new Rectangle(shown.x,
                             Math.max(0, shown.y -
                                      (visible.height - shown.height) / 2),
                             shown.width, visible.height));
        }
      catch (BadLocationException error) {}     // just do not scroll
      setCaretPosition(start);
      moveCaretPosition(end);
      // The focus may be elsewhere, and then the caret would hide it.
      getCaret().setSelectionVisible(true);
    }

    protected void load(File name)
      throws FileNotFoundException, IOException
    {
      // UTF-8 like the parsers, so positions in the text agree with theirs.
      Reader reader = new FileReader(name, StandardCharsets.UTF_8);
      load(name, null, reader);
      reader.close();
    }

    protected void load(File name, String version, Reader reader)
         throws FileNotFoundException, IOException
    {
      Highlighter highlighter = getHighlighter();
      highlighter.removeAllHighlights();
      showChanges(label("label.computing_changes", "Comparing…"));
      showErrors(null);
      read(reader, null);
      if (version == null) _file_name.setText(name.getName());
      else _file_name.setText(name.getName() + "[" + version + "]");
      try { _file_name.setToolTipText(name.getCanonicalPath()); }
      catch (java.io.IOException error) {}
      _revision_name.setText(" ");
    }
    
    /**
     * Highlights the changes in pattern, and records them: text without a
     * counterpart, also with renamed names in it, as own_kind; moved and
     * renamed text as CHANGED.
     */
    protected void
    initialize_highlighter(DifferenceMapper.MapperRanges pattern,
                           Painter default_painter, int own_kind)
    {
      DefaultHighlighter highlighter = (DefaultHighlighter)getHighlighter();
      String text = getText();

      highlighter.setDrawsLayeredHighlights(false);
      _own_kind = own_kind;
      _changes.clear();
      _current = -1;

      for (int i = 0, start = 0, size = pattern.getSizeOf(); i < size; i++)
        {
          i = pattern.getSequenceEnd(i);

          try 
            {
              int end, fat_end = pattern.getPointAt(i);
              DifferenceMapper.Translator next, current =
                (DifferenceMapper.Translator)pattern.getPropertyAt(i);

              if (current == null)
                if ((i + 1) >= size)
                  end = fat_end;
                else if (null == (next = (DifferenceMapper.Translator)
                                  pattern.getPropertyAt(i + 1)))
                  end = fat_end;
                else
                  end = next.getPrefixPosition();
              else
                if (current.getType() == DifferenceMapper.UP_BLOCK)
                  end = fat_end;
                else if ((i + 1) > size)
                  end = fat_end;
                else
                  end = current.getEndPosition();

              // A renamed name in inserted text is inserted text too.
              if (current == null ||
                  current.getType() == DifferenceMapper.RENAME_INSERT)
                addChange(text, start, end, own_kind);
              else if (current.getType() != DifferenceMapper.UP_BLOCK)
                addChange(text, start, end, CHANGED);

              if (current == null)
                highlighter.addHighlight(start, end, default_painter);
              else switch (current.getType())
                {
                case DifferenceMapper.COPY_BLOCK:
                  highlighter.addHighlight(start, end, _copy_painter);
                  break;
                case DifferenceMapper.MULTIPLE_COPY:
                  highlighter.addHighlight(start, end, _multiple_copy_painter);
                  break;
                case DifferenceMapper.RENAME:
                  highlighter.addHighlight(start, end, _rename_painter);
                  break;
                case DifferenceMapper.RENAME_INSERT:
                  highlighter.addHighlight(start, end, _rename_insert_painter);
                  break;
                default:
                }
            }
          catch (javax.swing.text.BadLocationException e) {}      

          start = pattern.getPointAt(i);
        }
      caretMoved();
    }

    /**
     * Records start to end, without white space around it, as a change of
     * kind.  It joins the last change if that has the same kind and only
     * white space lies between them.
     */
    private void addChange(String text, int start, int end, int kind)
    {
      start = Math.max(start, 0);
      end = Math.min(end, text.length());
      while (start < end && Character.isWhitespace(text.charAt(start)))
        start++;
      while (start < end && Character.isWhitespace(text.charAt(end - 1)))
        end--;
      if (start >= end) return;

      Change last = _changes.isEmpty() ? null : _changes.get(_changes.size() - 1);
      if (last != null && last.kind == kind && isBlank(text, last.end, start))
        last.end = Math.max(last.end, end);
      else
        _changes.add(new Change(start, end, kind));
    }

    protected class MapCaretListener implements CaretListener
    {
      private boolean _enabled = true;

      protected MapCaretListener() { super(); }

      private int getVisibleLine(MarkedTextArea area, int mark)
      {
        try
          {
            int position =
              area.viewToModel(area.getVisibleRect().getLocation());
            return area.getLineOfOffset(mark) - area.getLineOfOffset(position);
          }
        catch (BadLocationException error) { return 0; }
      }

      private void setVisibleLine(MarkedTextArea area,
                                  int line, int mark, int dot)
      {
        MapCaretListener listener = area.getListener();
        listener.setEnabled(false);
        try
          {
            Rectangle visible = area.getVisibleRect();
            int top_line = area.getLineOfOffset(mark) - line;
            int position = area.getLineStartOffset(top_line);
            visible.setLocation(area.modelToView(position).getLocation());
            area.scrollRectToVisible(visible);
          }
        catch (BadLocationException error) {} // really just do nothing!
        area.setCaretPosition(mark);
        area.moveCaretPosition(dot);
        area.getCaret().setSelectionVisible(true);
        listener.setEnabled(true);
      }

      public void caretUpdate(CaretEvent event)
      {
        if (_enabled && (_mapper != null))
          {
            int dot = event.getDot();
            int mark = event.getMark();
            try
              {
                if (event.getSource() == _base)
                  {
                    int other_mark = _mapper.baseToVariant(mark);
                    int other_dot = _mapper.baseToVariant(dot);
                    int line = getVisibleLine(_base, mark);
                    setVisibleLine(_variant, line, other_mark, other_dot);
                  }
                else if (event.getSource() == _variant)
                  {
                    int other_mark = _mapper.variantToBase(mark);
                    int other_dot = _mapper.variantToBase(dot);
                    int line = getVisibleLine(_variant, mark);
                    setVisibleLine(_base, line, other_mark, other_dot);
                  }
              }
            catch (IllegalArgumentException error) {}
          }
      }

      public void setEnabled(boolean value) { _enabled = value; }
    }
  }

  /**
   * An incremental search for one text area, shown below its header.  Each
   * keystroke looks for the text from where the search began; Enter or Down
   * goes to the next match, Shift+Enter or Up to the previous one, both
   * wrapping around the end.  The search ignores case unless the text has
   * an upper case letter.  Since a match is selected in the text area, the
   * other area follows it like any other selection.  Ctrl+F in the text
   * area opens the bar, Escape closes it.
   */
  protected class SearchBar extends JPanel
  {
    private final Color NOT_FOUND = new Color(255, 200, 200);

    private final MarkedTextArea _area;
    private final JTextField _field = new JTextField(20);
    private final JLabel _status = new JLabel();
    private final JButton _toggle;
    private final Color _normal;

    /** Where the current search began: matches are looked for from here. */
    private int _start;

    protected SearchBar(MarkedTextArea area)
    {
      super(new FlowLayout(FlowLayout.LEFT, 4, 2));
      _area = area;
      _normal = _field.getBackground();

      add(new JLabel(label("label.find", "Find:")));
      add(_field);
      add(button(label("action.find_previous", "Find previous")
                 + " (Shift+Enter, Up)",
                 "images/help_up.gif", event -> find(false)));
      add(button(label("action.find_next", "Find next") + " (Enter, Down)",
                 "images/help_down.gif", event -> find(true)));
      add(button(label("action.close", "Close") + " (Escape)",
                 "images/help_close.gif", event -> close()));
      add(_status);
      setVisible(false);

      _toggle = button(label("action.find", "Find") + " (Ctrl+F)",
                       "images/help_find.gif", event -> toggle());

      _field.getDocument().addDocumentListener(new DocumentListener()
        {
          public void insertUpdate(DocumentEvent event) { incremental(); }
          public void removeUpdate(DocumentEvent event) { incremental(); }
          public void changedUpdate(DocumentEvent event) { incremental(); }
        });
      _field.addActionListener(event -> find(true));    // Enter
      bind(_field, KeyEvent.VK_ENTER, InputEvent.SHIFT_DOWN_MASK,
           "find-previous", event -> find(false));
      bind(_field, KeyEvent.VK_UP, 0, "find-previous", event -> find(false));
      bind(_field, KeyEvent.VK_DOWN, 0, "find-next", event -> find(true));
      bind(_field, KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK,
           "find-next", event -> find(true));
      bind(_field, KeyEvent.VK_ESCAPE, 0, "close-find", event -> close());
      bind(_area, KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK,
           "open-find", event -> open());
    }

    /**
     * No width of its own: otherwise opening the bar, or a longer status
     * message, would change the width of its text area's column.
     */
    public Dimension getPreferredSize()
    {
      return new Dimension(0, super.getPreferredSize().height);
    }

    public Dimension getMinimumSize() { return getPreferredSize(); }

    /** The button in the header that opens and closes this bar. */
    protected JButton getToggle() { return _toggle; }

    private JButton button(String tip, String icon_path,
                           ActionListener listener)
    {
      return smallButton(tip, icon_path, listener);
    }

    protected void open()
    {
      _start = _area.getSelectionStart();
      setVisible(true);
      revalidate();
      _field.selectAll();
      _field.requestFocusInWindow();
    }

    protected void close()
    {
      setVisible(false);
      revalidate();
      _area.requestFocusInWindow();
    }

    protected void toggle()
    {
      if (isVisible()) close();
      else open();
    }

    /** Search again from where the search began, as the text changed. */
    private void incremental()
    {
      if (_field.getText().isEmpty())
        {
          showStatus(true, "");
          _area.setCaretPosition(Math.min(_start,
                                          _area.getDocument().getLength()));
        }
      else
        search(_start, true);
    }

    /** Go to the next or previous match, and search on from there. */
    protected void find(boolean forward)
    {
      if (!isVisible()) open();
      String query = _field.getText();
      String text = _area.getText();
      int selected = _area.getSelectionStart();
      boolean on_match = (_area.getSelectionEnd() - selected
                          == query.length())
        && text.regionMatches(ignoreCase(query), selected,
                              query, 0, query.length());
      int from;
      if (!forward) from = selected - 1;
      else if (on_match) from = selected + 1;
      else from = _area.getSelectionEnd();
      if (search(from, forward)) _start = _area.getSelectionStart();
    }

    /**
     * Selects the first match from position from in the given direction,
     * wrapping around the end of the text.  Returns whether there was one.
     */
    private boolean search(int from, boolean forward)
    {
      String query = _field.getText();
      if (query.isEmpty()) return false;
      String text = _area.getText();
      boolean fold = ignoreCase(query);
      boolean wrapped = false;
      int found = indexOf(text, query, from, forward, fold);
      if (found < 0)
        {
          found = indexOf(text, query, forward ? 0 : text.length(),
                          forward, fold);
          wrapped = true;
        }
      if (found < 0)
        {
          showStatus(false, label("error.message.string_not_found",
                                  "Search String not found"));
          return false;
        }
      showStatus(true, wrapped ? label("label.search_wrapped", "Wrapped")
                                : "");
      select(found, found + query.length());
      return true;
    }

    /** Smart case: an all lower case query also matches upper case. */
    private boolean ignoreCase(String query)
    {
      return query.equals(query.toLowerCase(Locale.ROOT));
    }

    private int indexOf(String text, String query,
                        int from, boolean forward, boolean fold)
    {
      int last = text.length() - query.length();
      if (forward)
        {
          for (int i = Math.max(from, 0); i <= last; i++)
            if (text.regionMatches(fold, i, query, 0, query.length()))
              return i;
        }
      else
        {
          for (int i = Math.min(from, last); i >= 0; i--)
            if (text.regionMatches(fold, i, query, 0, query.length()))
              return i;
        }
      return -1;
    }

    private void showStatus(boolean found, String message)
    {
      _field.setBackground(found ? _normal : NOT_FOUND);
      _status.setText(message);
    }

    /** Selects start to end, centering it vertically if it is not shown. */
    private void select(int start, int end)
    {
      _area.showSelection(start, end);
    }
  }

  /**
   * Lays out three components in a row: the first at the left, the second
   * centered in the whole row, and the third at the right.  The middle one
   * moves right when the first needs the room, and keeps clear of the
   * third; if the row is too narrow, the first is shortened, then the
   * middle one.  The width of the first does not count for the preferred
   * width, so a longer text there does not widen the column.
   */
  private static class HeaderRow implements LayoutManager
  {
    private static final int GAP = 6;

    public void addLayoutComponent(String name, Component component) {}

    public void removeLayoutComponent(Component component) {}

    public Dimension preferredLayoutSize(Container row)
    {
      Dimension middle = row.getComponent(1).getPreferredSize();
      Dimension right = row.getComponent(2).getPreferredSize();
      int height =
        Math.max(row.getComponent(0).getPreferredSize().height,
                 Math.max(middle.height, right.height));
      Insets insets = row.getInsets();
      return new Dimension(middle.width + 2 * (right.width + GAP) +
                           insets.left + insets.right,
                           height + insets.top + insets.bottom);
    }

    public Dimension minimumLayoutSize(Container row)
    {
      return preferredLayoutSize(row);
    }

    public void layoutContainer(Container row)
    {
      Insets insets = row.getInsets();
      int x0 = insets.left;
      int width = row.getWidth() - insets.left - insets.right;
      int height = row.getHeight() - insets.top - insets.bottom;
      Component left = row.getComponent(0);
      Component middle = row.getComponent(1);
      Component right = row.getComponent(2);
      int left_width = left.getPreferredSize().width;
      int middle_width = middle.getPreferredSize().width;
      int right_width = Math.min(right.getPreferredSize().width, width);

      int x = (width - middle_width) / 2;
      x = Math.max(x, left_width + GAP);
      x = Math.min(x, width - right_width - GAP - middle_width);
      if (x < 0)
        {
          x = 0;
          middle_width = Math.max(0, width - right_width - GAP);
        }
      left_width = Math.min(left_width, Math.max(0, x - GAP));

      place(left, x0, insets.top, left_width, height);
      place(middle, x0 + x, insets.top, middle_width, height);
      place(right, x0 + width - right_width, insets.top, right_width, height);
    }

    /** Places component in the given box, vertically centered. */
    private void place(Component component, int x, int y, int width,
                       int height)
    {
      int own = Math.min(component.getPreferredSize().height, height);
      component.setBounds(x, y + (height - own) / 2, width, own);
    }
  }

  /**
   * A button with just an icon and a tooltip, which does not take the
   * focus, so typing goes on in the search field or the text.
   */
  private static JButton smallButton(String tip, String icon_path,
                                     ActionListener listener)
  {
    JButton button =
      new JButton(new ImageIcon(Differencer.class.getResource(icon_path)));
    button.setToolTipText(tip);
    button.setMargin(new Insets(0, 0, 0, 0));
    button.setFocusable(false);
    button.addActionListener(listener);
    return button;
  }

  /** Lets the key with modifiers call listener while component has the focus. */
  private static void bind(JComponent component, int key, int modifiers,
                           String name, ActionListener listener)
  {
    component.getInputMap().put(KeyStroke.getKeyStroke(key, modifiers), name);
    component.getActionMap().put(name, new AbstractAction()
      {
        public void actionPerformed(ActionEvent event)
        {
          listener.actionPerformed(event);
        }
      });
  }

  /**
   *
   */
  class ClickListener extends MouseAdapter
  {
    LineDifferenceBar _bar;
    Caret _caret;

    ClickListener(LineDifferenceBar bar, MarkedTextArea area)
    {
      _bar = bar;
      _caret = area.getCaret();
    }

    public void mouseClicked(MouseEvent event)
    {
      LineRangeBar bar = (LineRangeBar)event.getSource();
      Point point = event.getPoint();

      _caret.setDot(bar.pointToPosition(point));
    }
  }

  protected class ComputeLocalDifference extends ForkUpdate
  {
    private String _language;
    private File _base_file, _variant_file;
    private boolean _do_renaming;

    public ComputeLocalDifference(String language,
                                  File base_file, File variant_file,
                                  boolean do_renaming)
    {
      super();
      _language = language;
      _base_file = base_file;
      _variant_file = variant_file;
      _do_renaming = do_renaming;
      start();
    }

    public ComputeLocalDifference(String language,
                                  File base_file, File variant_file)
    {
      this(language, base_file, variant_file, false);
    }

    public Object calculate()
    {
      try
        {
          COMPUTING.acquire();
        }
      catch (InterruptedException interrupted)
        {
          return null;
        }
      try
        {
          return compute();
        }
      finally
        {
          COMPUTING.release();
        }
    }

    private Object compute()
    {
      try
        {
          long last = System.currentTimeMillis();
          VersionSet base = new VersionSet();
          VersionSet variant = new VersionSet();
          base.addEntry(_base_file, _base_file);
          variant.addEntry(_base_file, _variant_file);
          _differencer = new DifferencerEngine(_do_renaming);
          /*
          System.err.println("Base = " + _base_file +
                             " " + base.getEntry(_base_file));
          System.err.println("Variant = " + _variant_file +
                             " " + variant.getEntry(_base_file));
          */
          _differencer.initialize(_language, base, variant);
          Difference difference = _differencer.difference(_base_file);
          DifferenceMapper mapper = new DifferenceMapper();
          mapper.initialize(difference);
          return new Computed(mapper, _differencer.getBaseErrors(),
                              _differencer.getVariantErrors());
        }
      catch (IOException e)
        {
          System.err.println(e);
          return null;
        }
      catch (RuntimeException e)
        {
          e.printStackTrace(System.err);
          return FAILED;
        }
    }

    public void update(Object value)
    {
      Computed computed = (Computed)value;
      if (computed == FAILED)
        {
          String failed = label("label.comparison_failed",
                                "Comparison failed");
          _base.showChanges(failed);
          _variant.showChanges(failed);
          return;
        }
      display((computed == null) ? null : computed.mapper());
      if (computed != null)
        {
          _base.showErrors(computed.baseErrors());
          _variant.showErrors(computed.variantErrors());
        }
    }
  }

  /** What a comparison computed: the difference and the syntax errors. */
  private record Computed(DifferenceMapper mapper,
                          List<SyntaxError> baseErrors,
                          List<SyntaxError> variantErrors) {}

  /** A comparison that failed with an exception. */
  private static final Computed FAILED = new Computed(null, null, null);

  /**
   * Limits how many differences are computed at the same time, for when
   * a directory comparison opens many windows at once.
   */
  private static final Semaphore COMPUTING =
    new Semaphore(Runtime.getRuntime().availableProcessors());

  private static void usage()
  {
    System.err.println("usage: ltdiff [--language=name] [--title=name] " +
                       "[base variant]");
    System.err.println("  base and variant are two files, or two directories: then a tab");
    System.err.println("  opens for each file that differs (as for git difftool --dir-diff);");
    System.err.println("  a file on one side only is compared with an empty file.");
    System.err.println("  --language: java, c, scheme, meson, word or byte; by default");
    System.err.println("  from the .java/.c/.h/.scm extension or the meson.build,");
    System.err.println("  meson.options or meson_options.txt name, else word.");
    System.err.println("  --title: the name for the tab, e.g. git's $MERGED;");
    System.err.println("  by default the file names.");
    System.err.println("  Without files, ltdiff opens an empty window.");
    System.exit(1);
  }

  /**
   * Adds a tab to window comparing base with variant.  The tab shows
   * title, or the file names if title is null or empty.  Without a
   * language, it is taken from the file names.
   */
  private static void openTab(DiffWindow window, String language,
                              File base, File variant, String title)
  {
    Differencer panel = new Differencer();
    panel._title = title;
    window.addTab(panel);

    if (language == null) language = languageOf(base, variant);
    panel.setLanguage(language);
    panel.showDifference(language, base, variant, true);
  }

  /**
   * Adds a tab to window for each file that differs between the directory
   * trees base_dir and variant_dir, in name order.  A file on one side
   * only is compared with an empty file.  Returns the number of tabs.
   */
  private static int compareDirectories(DiffWindow window, String language,
                                        File base_dir, File variant_dir)
  {
    TreeSet<String> names = new TreeSet<>();
    addFiles(base_dir.toPath(), names);
    addFiles(variant_dir.toPath(), names);

    int count = 0;
    for (String name : names)
      {
        File base = new File(base_dir, name);
        File variant = new File(variant_dir, name);
        try
          {
            if (base.isFile() && variant.isFile() &&
                Files.mismatch(base.toPath(), variant.toPath()) == -1)
              continue;                 // the same
            if (!base.isFile()) base = emptyFile(variant);
            if (!variant.isFile()) variant = emptyFile(base);
          }
        catch (IOException e)
          {
            System.err.println("ltdiff: " + name + ": " + e);
            continue;
          }
        openTab(window, language, base, variant, name);
        count++;
      }
    return count;
  }

  /**
   * Adds the names of the files below root, relative to root.  Links to
   * files count as files; git difftool links to work tree files.
   */
  private static void addFiles(Path root, TreeSet<String> names)
  {
    try (Stream<Path> paths = Files.walk(root))
      {
        paths.filter(Files::isRegularFile).
          forEach(path -> names.add(root.relativize(path).toString()));
      }
    catch (IOException e)
      {
        System.err.println("ltdiff: " + root + ": " + e);
      }
  }

  /** Whether file exists but is neither a file nor a directory, as /dev/null. */
  private static boolean isDevice(File file)
  {
    return file.exists() && !file.isFile() && !file.isDirectory();
  }

  /**
   * An empty temporary file with the same name as other, so that both
   * sides show the same name and get the same language.
   */
  private static File emptyFile(File other) throws IOException
  {
    File folder = Files.createTempDirectory("ltdiff-empty-").toFile();
    File empty = new File(folder, other.getName());
    folder.deleteOnExit();      // runs after the file's, which is registered later
    empty.createNewFile();
    empty.deleteOnExit();
    return empty;
  }

  /**
   * Asks for the base and then the variant, two files or two directories:
   * the second dialog asks for the same kind as the first, and starts in
   * the folder of the first.  The dialogs belong to parent, and the first
   * one starts at previous, if there is one.  Returns null if either
   * dialog is cancelled.
   */
  private static File[] chooseFiles(Component parent, File previous)
  {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
    // Absolute, or a relative command-line name would resolve against $HOME.
    if (previous != null) chooser.setSelectedFile(previous.getAbsoluteFile());
    chooser.setDialogTitle(label("label.base", "Base Version"));
    if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION)
      return null;
    File base = chooser.getSelectedFile();

    // A fresh chooser, so the file name field does not still show the base.
    chooser = new JFileChooser(base.getAbsoluteFile().getParentFile());
    chooser.setFileSelectionMode(base.isDirectory()
                                 ? JFileChooser.DIRECTORIES_ONLY
                                 : JFileChooser.FILES_ONLY);
    chooser.setDialogTitle(label("label.variant", "Variant Version"));
    if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION)
      return null;
    return new File[] { base, chooser.getSelectedFile() };
  }

  /**
   * Adds tabs to window comparing base with variant: one for two files,
   * one for each file that differs between two directories.  A device such
   * as /dev/null, which git difftool passes for an added or deleted file,
   * is an empty file.  Returns the number of tabs, or -1 if only one of
   * base and variant is a directory.
   */
  private static int openComparison(DiffWindow window, String language,
                                    File base, File variant, String title)
    throws IOException
  {
    if (base.isDirectory() && variant.isDirectory())
      return compareDirectories(window, language, base, variant);
    if (base.isDirectory() || variant.isDirectory()) return -1;
    if (isDevice(base)) base = emptyFile(variant);
    if (isDevice(variant)) variant = emptyFile(base);
    openTab(window, language, base, variant, title);
    return 1;
  }

  /** The language given with --language, or null. */
  private static String _language_option;

  /**
   * Asks for a base and a variant, two files or two directories, and adds
   * a tab to window for them, or one for each file that differs between
   * the directories, and selects the first of them.  The first dialog
   * starts at the base of the selected tab.  The language is that of --language, else it follows from the
   * file names.  Nothing changes if either dialog is cancelled.
   */
  static void chooseAndOpen(DiffWindow window)
  {
    Differencer selected = window.selected();
    File[] files = chooseFiles(window, selected == null ? null : selected._left);
    if (files == null) return;
    int first = window.getTabCount();
    String problem = null;
    try
      {
        int count = openComparison(window, _language_option,
                                   files[0], files[1], null);
        if (count > 0) window.selectTab(first);
        if (count < 0)
          problem = label("label.file_and_directory",
                          "Compare two files or two directories.");
        else if (count == 0)
          problem = label("label.no_files_differ", "No files differ.");
      }
    catch (IOException e)
      {
        problem = e.getMessage();
      }
    if (problem != null)
      JOptionPane.showMessageDialog(window, problem, "ltdiff",
                                    JOptionPane.INFORMATION_MESSAGE);
  }

  /** How many syntax errors the tip of a text lists at most. */
  private static final int MAX_ERRORS_SHOWN = 20;

  /** text, as HTML. */
  private static String html(String text)
  {
    return text.replace("&", "&amp;").replace("<", "&lt;")
      .replace(">", "&gt;");
  }

  /** A text from the resource bundle, or fallback if it is missing. */
  static String label(String key, String fallback)
  {
    try { return _bundle.getString(key); }
    catch (RuntimeException missing) { return fallback; }  // no bundle/key
  }

  public static void main(String[] args)
  {
    String language = null;
    String title = null;
    int next = 0;

    while (next < args.length && args[next].startsWith("-"))
      {
        String option = args[next++];
        if (option.equals("--title") && next < args.length)
          title = args[next++];
        else if (option.startsWith("--title="))
          title = option.substring("--title=".length());
        else if (option.equals("--language") && next < args.length)
          language = languageNamed(args[next++]);
        else if (option.startsWith("--language="))
          language = languageNamed(option.substring("--language=".length()));
        else
          usage();
      }

    _language_option = language;
    Configuration.get();        // reports problems in ~/.ltdiff at once

    // Without files, the window opens empty, for the choose button.
    DiffWindow window = new DiffWindow();
    if (next + 2 == args.length)
      {
        int count = 0;
        try
          {
            count = openComparison(window, language, new File(args[next]),
                                   new File(args[next + 1]), title);
          }
        catch (IOException e)
          {
            System.err.println("ltdiff: " + e);
            System.exit(1);
          }
        if (count < 0)
          {
            System.err.println("ltdiff: compare two files or two directories");
            usage();
          }
        if (count == 0)
          {
            System.err.println("ltdiff: no files differ");
            System.exit(0);
          }
      }
    else if (next != args.length)
      usage();
    window.open();
  }

  /** The languages that --language names. */
  private static final List<String> LANGUAGES =
    List.of("java", "c", "scheme", "meson", "word", "byte");

  /** The language that --language=name names; ends with the usage if none. */
  private static String languageNamed(String name)
  {
    String language = name.toLowerCase(Locale.ROOT);
    if (!LANGUAGES.contains(language))
      {
        System.err.println("ltdiff: unknown language: " + name);
        usage();
      }
    return language;
  }

  /**
   * The language implied by the file names: java, c, scheme, meson, or
   * null (word).
   */
  private static String languageOf(File base, File variant)
  {
    String left = base.getName(), right = variant.getName();
    if (left.endsWith(".java") && right.endsWith(".java")) return "java";
    if (isC(left) && isC(right)) return "c";
    if (left.endsWith(".scm") && right.endsWith(".scm")) return "scheme";
    if (isMeson(left) && isMeson(right)) return "meson";
    return null;
  }

  /**
   * Whether name is that of a Meson build or options file.  It need only
   * end in one, as the temporary files of git difftool do.
   */
  private static boolean isMeson(String name)
  {
    return name.endsWith("meson.build") || name.endsWith("meson.options")
      || name.endsWith("meson_options.txt");
  }

  /** Whether name is that of a C source or header file. */
  private static boolean isC(String name)
  {
    return name.endsWith(".c") || name.endsWith(".h");
  }
}
