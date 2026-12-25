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

package de.allerton.ltdiff;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Document;
import javax.swing.text.Element;
import javax.swing.text.ElementIterator;
import javax.swing.text.Highlighter;
import javax.swing.text.PlainDocument;
import javax.swing.text.html.HTML;

import de.allerton.ltdiff.util.Constrain;
import de.allerton.ltdiff.util.KMPSearch;
import de.allerton.ltdiff.util.ResourceHelper;

/**
 * This class implements a help dialog that displays HTML.
 * <BR>
 * Known bugs/limitations:<BR>
 * The HTML Panel does not work properly with HTML Frames for mainly
 * two reasons: firstly, hyperlink activation within a frame will not
 * replace the frame contents, but rather the contents of the whole
 * panel; secondly, the history does not care about frames.<BR>
 * The FindDialog window does not resize properly: the single line
 * text field should not expand vertically.<BR>
 * Mnemonics (key shortcuts) on buttons does not seem to work and thus
 * have been commented out.<BR>
 * Asynchronous HTML Page loading does not work and therefore has been
 * disabled (see method PageLoader.run() for details).<BR>
 * <P>
 * TODO:<BR>
 * Implement a "reload" button.<BR>
 * Toolbar icons could be nicer (see files images/help_*.gif).<BR>
 * Search: add option "find backwards".<BR>
 *
 * @author James J. Hunt
 */
public class Help extends JDialog
{
  /**
   * A magic string to mark a hyperlink in an HTML document that
   * is coded inside a comment and used to reference a document
   * that represents the preceding section.
   */
  public final static String PREV_SECTION = "PrevSection";

  /**
   * A magic string to mark a hyperlink in an HTML document that
   * is coded inside a comment and used to reference a document
   * that represents the succeeding section.
   */
  public final static String NEXT_SECTION = "NextSection";

  /**
   * A magic string to mark a hyperlink in an HTML document that
   * is coded inside a comment and used to reference a document
   * that represents the parent section.
   */
  public final static String PARENT_SECTION = "ParentSection";

  private JEditorPane html_pane;
  private History history;
  private PrevAction prevAction;
  private NextAction nextAction;
  private UpAction upAction;
  private IndexAction indexAction;
  private FindAction findAction;
  private PrevInHistoryAction prevInHistoryAction;
  private NextInHistoryAction nextInHistoryAction;
  private Cursor original_cursor;

  // Attributes
  private static ResourceBundle _bundle =
    ResourceBundle.getBundle("de.allerton.ltdiff.Resources");

  private static ResourceBundle _doc_bundle =
    ResourceBundle.getBundle("de.allerton.ltdiff.doc.Resources");

  /**
   * Creates a help dialog that displays the content referenced by a URL
   * property.
   */
  public Help()
  {
    this(null, null, false);
  }

  /**
   * Creates a help dialog that displays the content referenced by a URL
   * property.
   */
  public Help(Frame owner, String title, boolean modal)
  {
    this(owner, title, modal, null);
  }

  /**
   * Creates a help dialog that displays the content referenced by the
   * specified URL.
   * @param url The reference to the content to be displayed.
   */
  public Help(Frame owner, String title, boolean modal, URL url)
  {
    this(owner, title, modal, url, null);
  }

  /**
   * Creates a help dialog that displays the content referenced by the
   * specified URL.
   * @param url The reference to the content to be displayed, or null,
   *    if the content is to be specified later.
   * @param content The document that is referenced. If this parameter
   *    equals null, the document will automatically be loaded when
   *    needed by deferencing the URL.
   */
  public Help(Frame owner, String title, boolean modal, URL url,
                    Document content)
  {
    super(owner, title, modal);
    initObject();
    if (url != null)
      addPage(url, content);
  }

  /**
   * Common instance initialization method is called from constructors.
   */
  private void initObject()
  {
    //getAccessibleContext().
    //  setAccessibleName(_bundle.getString("title.help"));
    //getAccessibleContext().setAccessibleDescription
    // ("A help dialog for viewing HTML documents, and following their links");

    JScrollPane scroller = new JScrollPane();
    scroller.setPreferredSize(new Dimension(700, 420));
    scroller.setBorder(new BevelBorder(BevelBorder.LOWERED,
                                       Color.white, Color.gray));
    html_pane = new JEditorPane();
    original_cursor = html_pane.getCursor();
    html_pane.setEditable(false);
    html_pane.addHyperlinkListener(new HyperlinkUpdate());
    history = new History();
    JViewport vp = scroller.getViewport();
    vp.add(html_pane);
    vp.setBackingStoreEnabled(true);
    JPanel browser_panel = new JPanel();
    browser_panel.setBorder(new BevelBorder(BevelBorder.LOWERED,
                                            Color.white, Color.gray));
    browser_panel.setLayout(new BorderLayout());
    browser_panel.add(BorderLayout.CENTER, scroller);

    prevAction = new PrevAction();
    nextAction = new NextAction();
    upAction = new UpAction();
    findAction = new FindAction();
    indexAction = new IndexAction();
    AbstractAction closeAction = new CloseAction();
    prevInHistoryAction = new PrevInHistoryAction();
    nextInHistoryAction = new NextInHistoryAction();

    JMenuBar menubar = new JMenuBar();
    JMenu menu;
    JMenuItem menuItem;

    menu = new JMenu(_bundle.getString("title.navigate"));
    //menu.setMnemonic((int)'n');
    menuItem = menu.add(prevAction);
    //menuItem.setMnemonic((int)'v');
    menuItem.setIcon(null);
    menuItem = menu.add(nextAction);
    //menuItem.setMnemonic((int)'x');
    menuItem.setIcon(null);
    menuItem = menu.add(upAction);
    //menuItem.setMnemonic((int)'p');
    menuItem.setIcon(null);
    menuItem = menu.add(indexAction);
    //menuItem.setMnemonic((int)'i');
    menuItem.setIcon(null);
    menu.add(new JSeparator());
    menuItem = menu.add(findAction);
    //menuItem.setMnemonic((int)'f');
    menuItem.setIcon(null);
    menubar.add(menu);

    menu = new JMenu(_bundle.getString("title.history"));
    //menu.setMnemonic((int)'h');
    menuItem = menu.add(prevInHistoryAction);
    //menuItem.setMnemonic((int)'b');
    menuItem.setIcon(null);
    menuItem = menu.add(nextInHistoryAction);
    //menuItem.setMnemonic((int)'f');
    menuItem.setIcon(null);
    menubar.add(menu);
    history.menu = menu;

    setJMenuBar(menubar);

    JToolBar tool_bar = new JToolBar();
    JButton button;
    button = tool_bar.add(prevAction);
    button.setToolTipText(_bundle.getString("action.previous_section"));
    button.setText(null);
    button = tool_bar.add(nextAction);
    button.setToolTipText(_bundle.getString("action.next_section"));
    button.setText(null);
    button = tool_bar.add(upAction);
    button.setToolTipText(_bundle.getString("action.parent_section"));
    button.setText(null);
    button = tool_bar.add(prevInHistoryAction);
    button.setToolTipText(_bundle.getString("action.go_backward"));
    button.setText(null);
    button = tool_bar.add(nextInHistoryAction);
    button.setToolTipText(_bundle.getString("action.go_forward"));
    button.setText(null);
    button = tool_bar.add(indexAction);
    button.setToolTipText(_bundle.getString("action.index"));
    button.setText(null);
    button = tool_bar.add(findAction);
    button.setToolTipText(_bundle.getString("action.find"));
    button.setText(null);
    button = tool_bar.add(closeAction);
    button.setToolTipText(_bundle.getString("action.close"));
    button.setText(null);

    Container contentPane = getContentPane();
    contentPane.setLayout(new BorderLayout());
    contentPane.add(BorderLayout.CENTER, browser_panel);
    contentPane.add(BorderLayout.NORTH, tool_bar);
    addWindowListener(new WindowListener());
  }

  /**
   * Sets the URL that points to the index document.
   * @param key The key for the index document.
   */
  public void setIndex(String key)
  {
    URL link = de.allerton.ltdiff.doc.ResourceHelper.getURL(_doc_bundle, key);
    indexAction.link = link;
    indexAction.setEnabled(link != null);
  }

  /**
   * Sets the URL that points to the index document.
   * @param link The URL that points to the index document.
   */
  public void setIndex(URL link)
  {
    indexAction.link = link;
    indexAction.setEnabled(link != null);
  }

  /**
   * Returns the URL that points to the index document.
   * @return The URL that points to the index document.
   */
  public URL getIndex()
  {
    return indexAction.link;
  }

  private ImageIcon loadImage(String resource_name)
  {
    try
      {
        return
          new ImageIcon(ResourceHelper.loadImage(resource_name));
      }
    catch (NullPointerException e)
      {
        String message = _bundle.getString("warning.missing_resource");
        System.out.println(message + resource_name);
        System.out.flush();
        return null;
      }
  }

  private class PrevAction extends AbstractAction
  {
    URL link = null;

    PrevAction()
    {
      super(_bundle.getString("action.previous_section"),
            loadImage("images/help_prev.gif"));
    }

    public void actionPerformed(ActionEvent e)
    {
      if (link != null)
        addPage(link, null);
    }
  }

  private class NextAction extends AbstractAction
  {
    URL link = null;

    NextAction()
    {
      super(_bundle.getString("action.next_section"),
            loadImage("images/help_next.gif"));
    }

    public void actionPerformed(ActionEvent e)
    {
      if (link != null)
        addPage(link, null);
    }
  }

  private class PrevInHistoryAction extends AbstractAction
  {
    PrevInHistoryAction()
    {
      super(_bundle.getString("action.go_backward"),
            loadImage("images/help_backward.gif"));
    }

    public void actionPerformed(ActionEvent e)
    {
      if (history.hasPrev())
        {
          history.prev();
          updatePage();
        }
    }
  }

  private class NextInHistoryAction extends AbstractAction
  {
    NextInHistoryAction()
    {
      super(_bundle.getString("action.go_forward"),
            loadImage("images/help_forward.gif"));
    }

    public void actionPerformed(ActionEvent e)
    {
      if (history.hasNext())
        {
          history.next();
          updatePage();
        }
    }
  }

  private class UpAction extends AbstractAction
  {
    URL link = null;

    UpAction()
    {
      super(_bundle.getString("action.parent_section"),
            loadImage("images/help_up.gif"));
    }

    public void actionPerformed(ActionEvent e)
    {
      if (link != null)
        addPage(link, null);
    }
  }

  private class FindAction extends AbstractAction
  {
    FindAction()
    {
      super(_bundle.getString("title.find"),
            loadImage("images/help_find.gif"));
      /* alternatively (e.g. if we want use platform dependent images):
        super(null,
              (Icon)
              ((UIDefaults.LazyValue)
               LookAndFeel.makeIcon(Help.this.getClass(),
               "images/help_find.gif")).
              createValue(UIManager.getDefaults()));
      */
    }

    private FindDialog find_dialog = null;

    public void actionPerformed(ActionEvent e)
    {
      if (find_dialog == null)
        {
          find_dialog = new FindDialog(Help.this);
        }
      find_dialog.pack();
      find_dialog.show();
    }

    private class FindDialog extends JDialog
    {
      private JTextField text_field;
      private JCheckBox chbox_case_sens;
      private JCheckBox chbox_backwards;

      FindDialog(JDialog dialog)
      {
        super(dialog, _bundle.getString("title.find"), false);
        initObject();
      }

      private void initObject()
      {
        //getAccessibleContext().
        //  setAccessibleName(_bundle.getString("title.find"));
        //getAccessibleContext().setAccessibleDescription
        //  ("A find dialog that is part of the help dialog");
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());
        contentPane.add(BorderLayout.CENTER, new Middle_Field());
        contentPane.add(BorderLayout.SOUTH, new Bottom_Field());
        addWindowListener(new WindowListener());
        pack();
      }

      private class Middle_Field extends JPanel
      {
        protected Middle_Field()
        {
          setLayout(new GridBagLayout());
          JLabel label = new JLabel(_bundle.getString("label.find"));
          new Constrain(this, label, 0, 0, 1, 1,
                        GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                        0, 0, 4, 4, 2, 2);

          text_field = new JTextField();
          new Constrain(this, text_field, 1, 0, 2, 1,
                        GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                        1.0, 0, 4, 2, 2, 4);
          text_field.addActionListener(new GoAction());

          chbox_case_sens =
            new JCheckBox(_bundle.getString("check_box.case_sensitive"));
          new Constrain(this, chbox_case_sens, 1, 1, 1, 1,
                        GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                        1.0, 0, 2, 2, 0, 2);

          chbox_backwards =
            new JCheckBox(_bundle.getString("check_box.find_backwards"));
          new Constrain(this, chbox_backwards, 2, 1, 1, 1,
                        GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                        1.0, 0, 2, 2, 0, 4);
          chbox_backwards.setVisible(false); // Remove when backwards works!!

          new Constrain(this, new JPanel(), 0, 2, 3, 1,
                        GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                        1.0, 1.0);
        }
      }

      private class Bottom_Field extends ButtonBar
      {
        private JButton button_go;
        private JButton button_clear;
        private JButton button_close;

        Bottom_Field()
        {
          super();
          button_go = addButton(_bundle.getString("action.find"), 0);
          button_go.addActionListener(new GoAction());
          button_clear = addButton(_bundle.getString("action.clear"), 1);
          button_clear.addActionListener(new ClearAction());
          button_close = addButton(_bundle.getString("action.close"), 2);
          button_close.addActionListener(new CloseAction());
        }
      }

      private class GoAction extends AbstractAction
      {
        private Highlighter.HighlightPainter painter =
          new DefaultHighlighter.DefaultHighlightPainter(null);

        private boolean startInside = false;

        /**
         * Returns the plain text of the specified document.
         */
        private String getPlainText(Document doc)
        {
          ElementIterator iterator = new ElementIterator(doc);
          Element elem;
          String text = null;
          elem = iterator.next();
          try
            {
              text = doc.getText(elem.getStartOffset(),
                                 elem.getEndOffset() - elem.getStartOffset());
            }
          catch (BadLocationException ex)
            {
              String message =
                _bundle.getString("warning.unexpected_exception");
              System.out.println(message +
                                 " Help.FindDialog.GoAction.this." +
                                 "getPlainText(javax.swing.text.Document): " +
                                 ex);
              System.out.flush();
              text = "";
            }
          return text;
        }

        private void highlight(int startpos, int endpos)
        {
          try
            {
              Highlighter highlighter = html_pane.getHighlighter();
              highlighter.addHighlight(startpos, endpos, painter);
              startInside = true;
              html_pane.getCaret().setDot(startpos);
              html_pane.setVisible(true);
            }
          catch (BadLocationException e)
            {
              String message =
                _bundle.getString("warning.unexpected_exception");
              System.out.println(message +
                                 " Help.FindDialog.GoAction.this." +
                                 "highlight(int, int): " + e);
              System.out.flush();
            }
        }

        /**
         * This method is called from the actionPerformed method when the
         * search string could not be found. It shows an appropriate dialog.
         */
        private void showDialog(String text, KMPSearch search,
                                String search_string, boolean backwards)
        {
          if (startInside) // not found until beginning/end of document
            {
              String question = (backwards) ?
                _bundle.getString("popup.message.beginning_reached") :
                _bundle.getString("popup.message.end_reached");
              String title = _bundle.getString("popup.title.wrap");
              int choice =
                JOptionPane.showConfirmDialog(FindDialog.this,
                                              question, title,
                                              JOptionPane.OK_CANCEL_OPTION,
                                              JOptionPane.QUESTION_MESSAGE);
              if (choice == JOptionPane.OK_OPTION)
                {
                  startInside = false;
                  performSearch(text, search, search_string, backwards);
                  // once again over the whole text
                }
            }
          else // not at all found
            {
              String message =
                _bundle.getString("error.message.string_not_found");
              String title =
                _bundle.getString("error.find");
              JOptionPane.showMessageDialog(FindDialog.this,
                                            message, title,
                                            JOptionPane.ERROR_MESSAGE);
            }
        }

        private void performSearch(String text, KMPSearch search,
                                   String search_string, boolean backwards)
        {
          int dot = html_pane.getCaret().getDot();
          int pos = (startInside) ?
            (backwards) ? dot - 1 : dot + 1 :
            (backwards) ? text.length() - 1 : 0;
          pos = search.find(text, pos);
          if (pos >= 0)
            highlight(pos, pos + search_string.length());
          else
            showDialog(text, search, search_string, backwards);
        }

        public void actionPerformed(ActionEvent e)
        {
          Highlighter highlighter = html_pane.getHighlighter();
          highlighter.removeAllHighlights(); // remove old highlight, if any
          String search_string = text_field.getText();
          if (search_string.length() == 0) // nothing new to search
            return;
          String text = getPlainText(html_pane.getDocument());
          boolean case_sensitive = chbox_case_sens.isSelected();
          boolean backwards = chbox_backwards.isSelected();
          KMPSearch search = new KMPSearch(search_string, !case_sensitive);
          performSearch(text, search, search_string, backwards);
        }
      }

      private class ClearAction extends AbstractAction
      {
        public void actionPerformed(ActionEvent e)
        {
          text_field.setDocument(new PlainDocument());
        }
      }

      private class CloseAction extends AbstractAction
      {
        public void actionPerformed(ActionEvent e)
        {
          FindDialog.this.dispose();
        }
      }

      private class WindowListener extends WindowAdapter
      {
        public void windowClosing(WindowEvent event)
        {
          FindDialog.this.dispose();
        }
      }
    }
  }

  private class IndexAction extends AbstractAction
  {
    URL link = null;

    IndexAction()
    {
      super(_bundle.getString("action.index"),
            loadImage("images/help_index.gif"));
    }

    public void actionPerformed(ActionEvent e)
    {
      if (link != null) addPage(link, null);
    }
  }

  private class CloseAction extends AbstractAction
  {
    CloseAction()
    {
      super(_bundle.getString("action.close"),
            loadImage("images/help_close.gif"));
    }

    public void actionPerformed(ActionEvent e) { Help.this.dispose(); }
  }

  private class WindowListener extends WindowAdapter
  {
    public void windowClosing(WindowEvent event) { Help.this.dispose(); }
  }

  /**
   * Adds url and content to the history and displays it.
   * @param key The key for the content to be displayed.
   */
  public void addPage(String key)
  {
    URL url = de.allerton.ltdiff.doc.ResourceHelper.getURL(_doc_bundle, key);
    try { addPage(url, null); }
    catch (NullPointerException error)
      {
        throw new NullPointerException("URL: " + key);
      }
  }

  /**
   * Adds url and content to the history and displays it.
   * @param url The reference to the content to be displayed.
   */
  public void addPage(URL url) { addPage(url, null); }

  /**
   * Adds url and content to the history and displays it.
   * @param url The reference to the content to be displayed.
   * @param document The content that is referenced. If this parameter
   *    equals null, the content will automatically be loaded when
   *    needed.
   * @exception NullPointerException If url equals null.
   */
  public void addPage(URL url, Document content)
  {
    if (url == null)
      throw new NullPointerException("URL");
    history.add(url, content);
    updatePage();
  }

  /**
   * Initiates loading a new page.
   */
  private void updatePage()
  {
    prevAction.setEnabled(false);
    nextAction.setEnabled(false);
    upAction.setEnabled(false);
    findAction.setEnabled(false);
    nextInHistoryAction.setEnabled(history.hasNext());
    prevInHistoryAction.setEnabled(history.hasPrev());
    SwingUtilities.invokeLater(new PageLoader());
  }

  /**
   * Notification of a change relative to a hyperlink.
   */
  private class HyperlinkUpdate implements HyperlinkListener
  {
    public void hyperlinkUpdate(HyperlinkEvent e)
    {
      if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED)
        addPage(e.getURL());
    }
  }

  /**
   * A temporary class that loads synchronously (although later than
   * the request so that a cursor change can be done).
   */
  private class PageLoader implements Runnable
  {
    private boolean restore_cursor_pending;

    PageLoader()
    {
      html_pane.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
      restore_cursor_pending = false;
    }

    private URL makeURL(String url)
    {
      URL base = (URL)history.getReference();
      try
        {
          return new URL(base, url);
        }
      catch (MalformedURLException e)
        {
          String message =
          _bundle.getString("warning.unexpected_exception");
          System.out.println(message +
            " Help.PageLoader.this.makeURL(String): " + e);
          System.out.flush();
          return null;
        }
    }

    private final String
      SPECIAL_COMMENT_LEAD_IN = "@de.allerton.ltdiff.Help:";

    private void parseComment(String comment)
    {
      if (comment.startsWith(SPECIAL_COMMENT_LEAD_IN))
        {
          String name = null, value = null;
          if (comment.length() > SPECIAL_COMMENT_LEAD_IN.length())
            {
              String attr =
                comment.substring(SPECIAL_COMMENT_LEAD_IN.length());
              int separator_pos = attr.indexOf('=');
              if (separator_pos >= 0)
                {
                  if (separator_pos > 0)
                    name = attr.substring(0, separator_pos).trim();
                  if (separator_pos + 1 < attr.length())
                    value = attr.substring(separator_pos + 1).trim();
                }
              else
                name = attr.trim();
            }
          if (PREV_SECTION.equals(name))
            prevAction.link = makeURL(value);
          else if (NEXT_SECTION.equals(name))
            nextAction.link = makeURL(value);
          else if (PARENT_SECTION.equals(name))
            upAction.link = makeURL(value);
        }
    }

    private void extractNavigationLinks()
    {
      prevAction.link = null;
      nextAction.link = null;
      upAction.link = null;
      ElementIterator iterator = new ElementIterator(html_pane.getDocument());
      Element element;
      while ((element = iterator.next()) != null)
        {
          if (element.isLeaf())
            {
              AttributeSet attr = element.getAttributes();
              if (attr.isDefined(HTML.Attribute.COMMENT))
                parseComment(attr.getAttribute(HTML.Attribute.COMMENT).
                             toString());
            }
        }
      prevAction.setEnabled(prevAction.link != null);
      nextAction.setEnabled(nextAction.link != null);
      upAction.setEnabled(upAction.link != null);
    }

    public void run()
    {
      if (restore_cursor_pending)
        {
          // restore the original cursor
          html_pane.setCursor(original_cursor);

          // [PENDING: remove this when automatic validation is activated.]
          Container parent = html_pane.getParent();
          parent.repaint();

          extractNavigationLinks();
          findAction.setEnabled(true);

          restore_cursor_pending = false;
        }
      else
        {
          try
            {
              html_pane.getCaret().setDot(0);
              Document document = (Document)history.getContent();
              if (document != null) // already loaded into memory
                html_pane.setDocument(document);
              else // must load
                {
                  //[PENDING: asynchronous loading does not work properly,
                  //because the page property change event is lost
                  //somwhere, and method extractNavigationLinks() is
                  //executed too early, i.e. when loading the document
                  //has not been completed.]
                  //
                  //html_pane.setPage((URL)history.getReference());
                  //document = html_pane.getDocument();

                  //[PENDING: As a temporary hack, do synchronous loading:]
                  URL page = (URL)history.getReference();
                  java.net.URLConnection conn = page.openConnection();
                  String type = conn.getContentType();
                  if (type != null)
                    html_pane.setContentType(type);
                  java.io.InputStream in = conn.getInputStream();
                  document = html_pane.getEditorKit().createDefaultDocument();
                  document.putProperty(Document.StreamDescriptionProperty,
                                       page);

                  // The below html_pane.read(in, document) somtimes hangs
                  // while executing method
                  // getSystemResourceAsStream0("javax/swing/text/html/parser/html32.bdtd")
                  // in class
                  // javax.swing.text.parser.html.ParserDelegator.class;
                  // this seems to happen due to race conditions.
                  // The following Thread.sleep(1000) is a temporary
                  // workaround that does not fix the bug, but lowers
                  // the probability of getting stuck.
                  /*
                  try
                    {
                      Thread.sleep(1000);
                    }
                  catch (InterruptedException ex)
                    {
                      String message =
                        _bundle.getString("warning.unexpected_exception");
                      System.out.println(message +
                        " Help.PageLoader.this.run(): " + ex);
                      System.out.flush();
                    }
                  */
                  html_pane.read(in, document);
                  html_pane.setDocument(document);

                  history.setContent(document);
                }
            }
          catch (IOException e)
            {
              html_pane.
                setDocument(HTMLFactory.
                            errorPage(_bundle.getString("error.read"),
                                      e.toString()));
            }
          finally
            {
              // asynchronous loading:
              //
              // schedule the cursor to revert after
              // the paint has happened.
              // restore_cursor_pending = true;
              // SwingUtilities.invokeLater(this);

              // synchronous loading: restore the original cursor
              // right now!
              html_pane.setCursor(original_cursor);
              // [PENDING: remove next line when automatic
              // validation is activated.]
              html_pane.getParent().repaint();
              extractNavigationLinks();
              findAction.setEnabled(true);
            }
        }
    }
  }

  /**
   * This class implements a history that stores data in each of its
   * entries and allows to go back and forward among the entries, just
   * as used in a browser, for example. Each entry consists of a
   * reference (e.g. a URL) and the actual content that is referred to
   * (e.g. a HTML document).
   */
  private class History
  {
    private ArrayList<Object> references = new ArrayList<>();
    private ArrayList<Object> contents = new ArrayList<>();
    private int index = 0; // index of current + 1
    JMenu menu;

    /**
     * Creates a new History which is initially empty.
     */
    History() {}

    /**
     * Creates a new History with the given reference and content as
     * the first entry.
     * @param reference A reference (e.g. a URL) to the content.
     * @param content The actual content (e.g. a HTML document).
     */
    History(Object reference, Object content)
    {
      add(reference, content);
    }

    /**
     * Returns the number of entries that are currently in the history.
     * @return The number of entries that are currently in the history.
     */
    int size() { return references.size(); }

    /**
     * Returns the current position in the history, starting with 0.
     * @return The current position in the history, starting with 0.
     *    The value -1 indicates that the history is empty.
     */
    int getIndex() { return index - 1; }

    /**
     * Uses reference and content to create a new entry and inserts it
     * after the current. Any other entries after the current will be
     * lost.
     */
    void add(Object reference, Object content)
    {
      // the entries after the current one are lost
      contents.subList(index, contents.size()).clear();
      contents.add(content);
      references.subList(index, references.size()).clear();
      references.add(reference);
      index++;
      //if (menu != null)
      //menu.add(new Action(reference));
    }

    /**
     * Returns true, if there is another entry before the current.
     */
    boolean hasPrev() { return index > 1; }

    /**
     * Moves to the previous entry in the history, if there is a
     * previous entry. Otherwise, this method has no effect.
     */
    void prev() { if (hasPrev()) index--; }

    /**
     * Returns true, if there is another entry after the current.
     */
    boolean hasNext() { return index < references.size(); }

    /**
     * Moves to the next entry in the history, if there is a next
     * entry. Otherwise, this method has no effect.
     */
    void next() { if (hasNext()) index++; }

    /**
     * Sets the reference for the current position in the history.
     * @exception IndexOutOfBoundsException If the history is empty.
     */
    void setReference(Object reference)
    {
      references.set(index - 1, reference);
    }

    /**
     * Returns the reference at the current position in the history.
     * @exception IndexOutOfBoundsException If the history is empty.
     */
    Object getReference() { return references.get(index - 1); }

    /**
     * Sets the content for the current position in the history.
     * @exception IndexOutOfBoundsException If the history is empty.
     */
    void setContent(Object content)
    {
      contents.set(index - 1, content);
    }

    /**
     * Returns the content at the current position in the history.
     * @exception IndexOutOfBoundsException If the history is empty.
     */
    Object getContent() { return contents.get(index - 1); }
  }

  /**
   * This is just a simple wrapper for stand-alone use of this class.
   * It is intended for demonstrating & testing purposes.
   */
  public static void main(String argv[])
  {
    if (argv.length != 1)
      {
        System.out.println("HTMLPanel: Syntax: HTMLPanel <URL>");
        System.out.flush();
        System.exit(-1);
      }
    Help help_dialog = null;
    try
      {
        URL url = new URL(argv[0]);
        help_dialog = new Help(null, "Help Test", false, url);
        help_dialog.setIndex(url);
      }
    catch (MalformedURLException e)
      {
        System.out.println("Malformed URL: " + e);
        System.out.println("Call without arguments to display syntax.");
        System.out.flush();
        System.exit(-1);
      }
    catch (IOException e)
      {
        System.out.println("IOException: " + e);
        System.out.flush();
        System.exit(-1);
      }
    help_dialog.pack();
    help_dialog.show();
  }
}
