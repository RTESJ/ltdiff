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

package de.allerton.ltdiff.compare;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;
import java.io.Externalizable;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import javax.accessibility.AccessibleText;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.border.BevelBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.text.Caret;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;

import de.allerton.analysis.language.Language;
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;
import de.allerton.analysis.suffix.Tree;
import de.allerton.ltdiff.util.Constrain;
import de.allerton.ltdiff.util.ForkUpdate;

/*
 * NOTE: Differencer should implement Externalizable for explicit
 * serialization of the bean when versioning and serialization functionality
 * is needed.
 */
public class Differencer extends DifferencePanel implements Externalizable
{
  /** This is the left text area which displays the base version */
  protected MarkedTextArea _base;

  /** This is the right text area which displays the changed version */
  protected MarkedTextArea _variant;

  protected VersionSet _versionSet;

  /** This DifferenceBar shows the correlation between the two text areas. */
  protected DifferenceBar _bar;

  /** This is the font used for text display. */
  protected FontMetrics _metrics;

  /** The DifferenceMapper is a map between positions in the two files. */
  protected DifferenceMapper _mapper;

  private static ResourceBundle resources;
  static
  {
    String class_name = "de.allerton.analysis.Resources";
    Locale locale = Locale.getDefault();
    String locale_name = locale.toString();

    try
      {
        resources = ResourceBundle.getBundle(class_name, locale);
      }
    catch (MissingResourceException mre)
      {
        System.err.println(class_name + "_" + locale_name +
                           ".class not found.");
      }
  }

  /** This is the painter for coloring deleted text. */
  private Painter _delete_painter = new Painter();

  /** This is the painter for coloring inserted text. */
  private Painter _insert_painter = new Painter();

  /** This is the painter for coloring copied text. */
  private Painter _copy_painter = new Painter();

  /** This is the painter for coloring text that was copied more than once. */
  private Painter _multiple_copy_painter = new Painter();

  /** This is the painter for coloring unchanged text. */
  private Painter _up_sequence_painter = new Painter();

  /** This is the painter for coloring renamed identifiers. */
  private Painter _rename_painter = new Painter();

  /*
   * Used for versioning in explicit serialization of the bean.
   * Get the _serial_version_UID by executing the JDK tool serialver on the
   * bean class file.
   */
  private final static long _serial_version_UID = 0L;
  private final static int _version_number = 1;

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
    _bar = new DifferenceBar();
    new Constrain(this, _bar, 1, 1, 1, 1,
                  GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                  0, 1.0, 2, 2, 2, 2);
    _metrics = getFontMetrics(font);

    _bar.getLeft().addMouseListener(new ClickListener(_bar, _base));
    _bar.getRight().addMouseListener(new ClickListener(_bar, _variant));

    setForeground(Color.black);
    setBackground(Color.gray);
    setInsertColor(Color.cyan);
    setDeleteColor(Color.red);
    setCopyColor(Color.green);
    setMultipleCopyColor(Color.yellow);
    setUpSequenceColor(Color.white);
    setRenameColor(Color.magenta);
  }

  /**
   * This in an internal routine for recalculating and then displaying
   * the difference bwteen two files.  It is only activated when both
   * files have been loaded and the language has been set.  Calculation
   * is done in a separate thread.
   */
  public boolean showDifference()
  {
    if ((_language == null) || (_base_file == null) || (_variant_file == null))
      return false;
    else
      {
        new ComputeDifference(_language, _base_file, _variant_file,
                              _versionSet);
        return true;
      }
  }

  public void initialize(DifferenceMapper mapper)
  {
    if (mapper != null)
      {
        _mapper = mapper;
        _bar.initialize(_mapper);

        _base.initialize_highlighter(_mapper.getBaseRanges(), _delete_painter);
        _variant.initialize_highlighter(_mapper.getVariantRanges(),
                                          _insert_painter);
        repaint();
      }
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
   * Set the up sequence color of the component. This is a bound and
   * constrained property.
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

  private Language _language = null;

  /**
   * Set the language for the differencing engine.
   */
  public void setLanguage(Language newLang)
  {
    Language oldLang = getLanguage();

    try
      {
        // Report vetoable property update to registered listeners.
        fireVetoableChange("language", oldLang, newLang);
        _language = newLang;
        // Report bound property update to registered listeners.
        firePropertyChange("language", oldLang, _language);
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
  public Language getLanguage() { return _language; }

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
   * Note: This method can be removed for an invisible bean.
   */
  public Dimension getMinimumSize()
  {
    return new Dimension(10 * _metrics.getMaxAdvance() + 10,
                         4 * _metrics.getHeight() + 10);
  }

  /*
   * Implement preferred size method.
   * Note: This method can be removed for an invisible bean.
   */
  public Dimension getPreferredSize()
  {
    /* replace this code with source code specific to your bean */
    return new Dimension(80 * _metrics.getMaxAdvance() + 10,
                         30 * _metrics.getHeight() + 10);
  }

  /*
   * This method is only called if this class implements Externalizable.
   * It provides explicit control of the serialization of the data fields
   * in the bean.
   */
  public void writeExternal(ObjectOutput out) throws IOException
  {
    out.writeLong(_serial_version_UID);
    out.writeInt(_version_number);

    Rectangle bounds = getBounds();
    out.writeInt(bounds.x);
    out.writeInt(bounds.y);
    out.writeInt(bounds.width);
    out.writeInt(bounds.height);

    writeColor(out, getBackground());
    writeColor(out, getForeground());
    writeColor(out, getDeleteColor());
    writeColor(out, getInsertColor());
    writeColor(out, getCopyColor());
    writeColor(out, getMultipleCopyColor());
    writeColor(out, getUpSequenceColor());
    writeColor(out, getRenameColor());
  }

  /*
   * This method is only called if this class implements Externalizable.
   * If provides explicit control of the deserialization of the data fields
   * in the bean.
   */
  public void readExternal(ObjectInput in) throws IOException,
    ClassNotFoundException
  {
    long serial = in.readLong();
    if (serial != _serial_version_UID)
      {
        throw new
          IOException("Serial verion identifier mismatch in bean Differencer");
      }
    int version = in.readInt();

    if (version == _version_number)
      {
        int x = in.readInt();
        int y = in.readInt();
        int width = in.readInt();
        int height = in.readInt();
        setBounds(x, y, width, height);

        setBackground(readColor(in));
        setForeground(readColor(in));
        setDeleteColor(readColor(in));
        setInsertColor(readColor(in));
        setCopyColor(readColor(in));
        setMultipleCopyColor(readColor(in));
        setUpSequenceColor(readColor(in));
        setRenameColor(readColor(in));
      }
    else
      {
        /* handle deserialization of old versions */
      }
  }

  static class Window_Listener extends WindowAdapter
  {
    public void windowClosing(WindowEvent event) { System.exit(0); }
  }

  private void test(String[] args)
  {
    String base_name = "test/test-1a.txt";
    String variant_name = "test/test-1b.txt";
    Language language = Language.getLanguage(Language.DEFAULT);

    switch (args.length)
      {
      case 3: language = Language.getLanguage(args[2]);
      case 2: base_name = args[1];
      case 1: variant_name = args[0];
      case 0: break;
      default:
          language = Language.getLanguage(args[2]);
          base_name = args[1];
          variant_name = args[0];
//  default:
//      System.err.print("Too many arguments to Differencer.main()!");
//      System.exit(1);
      }

    _versionSet = new VersionSet();
    for (int i=3; (i+1)<args.length; i+=2)
      {
        File source = new File(args[i]);
        File summary = new File(args[i+1]);
        //System.err.println("  "+source+", "+summary);
        _versionSet.addEntry(source, source, summary);
      }

    setBase(new File(base_name));
    setVariant(new File(variant_name));
    setLanguage(language);
    showDifference();
  }

  static public void main(String[] args)
  {
    Differencer panel = new Differencer();
    JFrame window = new JFrame("Difference Test");
    window.addWindowListener(new Window_Listener());
    window.getContentPane().add("Center", panel);
    window.pack();
    panel.test(args);
    window.show();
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

      if (last_char == null)    // This should never happen!!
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

    /**
     *  Constructor support method
     */

    protected MarkedTextArea(int x_pos, Font font)
    {
      super();
      setEditable(false);

      addCaretListener(_listener);
      getCaret().setBlinkRate(0);
      getCaret().setVisible(true);

      JScrollPane scroller = new JScrollPane();
      JViewport port = scroller.getViewport();
      JPanel header = new JPanel();

      header.add(_file_name);
      header.add(_revision_name);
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

    protected void load(File name)
         throws FileNotFoundException, IOException
    {
      Highlighter highlighter = getHighlighter();
      highlighter.removeAllHighlights();

      // UTF-8 like the parsers, so positions in the text agree with theirs.
      FileReader reader =
        new FileReader(name, java.nio.charset.StandardCharsets.UTF_8);
      read(reader, null);
      reader.close();

      _file_name.setText(name.getName());
      try { _file_name.setToolTipText(name.getCanonicalPath()); }
      catch (java.io.IOException error) {}
      _revision_name.setText(" ");
    }

    protected void
    initialize_highlighter(DifferenceMapper.MapperRanges pattern,
                           Painter default_painter)
    {
      DefaultHighlighter highlighter = (DefaultHighlighter)getHighlighter();

      highlighter.setDrawsLayeredHighlights(false);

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
                else if (null ==
                         (next = (DifferenceMapper.Translator)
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

              if (current == null)
                highlighter.addHighlight(start, end, default_painter);
              else switch (current.getType())
                {
                case DifferenceMapper.RENAME:
                  highlighter.addHighlight(start, end, _rename_painter);
                  break;
                case DifferenceMapper.COPY_BLOCK:
                  highlighter.addHighlight(start, end, _copy_painter);
                  break;
                case DifferenceMapper.MULTIPLE_COPY:
                  highlighter.addHighlight(start, end, _multiple_copy_painter);
                  break;
                default:
                }
            }
          catch (javax.swing.text.BadLocationException e) {}

          start = pattern.getPointAt(i);
        }
    }

    protected class MapCaretListener implements CaretListener
    {
      private boolean _enabled = true;

      protected MapCaretListener() { super(); }

      public void caretUpdate(CaretEvent event)
      {
        if (_enabled)
          {
            int dot = event.getDot();
            int mark = event.getMark();

            if (event.getSource() == _base)
              {
                Caret caret = _variant.getCaret();
                MapCaretListener listener = _variant.getListener();
                listener.setEnabled(false);
                caret.setDot(_mapper.baseToVariant(mark));
                caret.moveDot(_mapper.baseToVariant(dot));
                caret.setVisible(true);
                listener.setEnabled(true);
              }
            else if (event.getSource() == _variant)
              {
                Caret caret = _base.getCaret();
                MapCaretListener listener = _base.getListener();
                listener.setEnabled(false);
                caret.setDot(_mapper.variantToBase(mark));
                caret.moveDot(_mapper.variantToBase(dot));
                caret.setVisible(true);
                listener.setEnabled(true);
              }
          }
        else
          {
            if (event.getSource() == _base)
              {
                Caret caret = _variant.getCaret();
                caret.setVisible(true);
              }
            else if (event.getSource() == _variant)
              {
                Caret caret = _base.getCaret();
                caret.setVisible(true);
              }
          }
      }

      public void setEnabled(boolean value) { _enabled = value; }
    }
  }

  /**
   *
   */
  class ClickListener extends MouseAdapter
  {
    DifferenceBar _bar;
    Caret _caret;

    ClickListener(DifferenceBar bar, MarkedTextArea area)
    {
      _bar = bar;
      _caret = area.getCaret();
    }

    private int pointToOffset(RangeBar bar, Point point)
    {
      Dimension size = bar.getSize();
      float ratio = (((float)_bar.getLength()) / ((float)size.height));

      return Math.round(point.y * ratio);
    }

    public void mouseClicked(MouseEvent event)
    {
      RangeBar bar = (RangeBar)event.getSource();
      Point point = event.getPoint();

      _caret.setDot(pointToOffset(bar, point));
    }
  }

  protected class ComputeDifference extends ForkUpdate
  {
    private Language _language;
    private File _base_file, _variant_file;
    private VersionSet _versionSet;

    public
    ComputeDifference(Language language, File base_file, File variant_file,
                      VersionSet versionSet)
    {
      super();
      _language = language;
      _base_file = base_file;
      _variant_file = variant_file;
      _versionSet = versionSet;
      System.err.println("compute difference: " + _language.getName() + " " +
                         _base_file + " " + _variant_file);
      start();
    }

    public Object calculate()
    {
      try
        {
          long last = System.currentTimeMillis();

          ParserResult base_parse = _language.parse(_base_file, _versionSet);
          SymbolTable table = base_parse.getTable();
          if (table != null) table.resolve();
          _language.tokenize(base_parse);
          ChunkList base_chunks = base_parse.getChunks();

          System.err.print("Parsed " + _base_file + "\t");
          System.err.println(System.currentTimeMillis() - last);
          last = System.currentTimeMillis();

          ParserResult variant_parse =
              _language.parse(_variant_file, _versionSet);
          table = variant_parse.getTable();
          if (table != null) table.resolve();
          _language.tokenize(variant_parse);
          ChunkList variant_chunks = variant_parse.getChunks();

          System.err.print("Parsed " + _variant_file + "\t");
          System.err.println(System.currentTimeMillis() - last);
          last = System.currentTimeMillis();

          Tree tree = new Tree(base_chunks);
          System.err.print("Build Tree\t");
          System.err.println(System.currentTimeMillis() - last);
          last  = System.currentTimeMillis();

          Difference diff = tree.difference(variant_chunks);

          System.err.print("Calculated Difference\t");
          System.err.println(System.currentTimeMillis() - last);

          _worker = null;       // make class non restartable.
          DifferenceMapper mapper = new DifferenceMapper();

          Mapping map =
            _language.findRenaming(diff, base_parse, variant_parse, null,
                                   new RenamingStatistics());
          if (map != null) map.insertRenamed(diff);
          mapper.initialize(diff);

          return mapper;
        }
      catch (IOException e)
        {
          System.err.println(e);
          return null;
        }
    }

    public void update(Object value) { initialize((DifferenceMapper)value); }
  }
}
