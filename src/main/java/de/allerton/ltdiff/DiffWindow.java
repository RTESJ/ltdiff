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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import de.allerton.ltdiff.Configuration.Highlight;

/**
 * A window with a tab for each comparison.  As in a web browser, a tab
 * can be dragged to another place in its row, onto another ltdiff window
 * to move it there, or out of all of them into a new window.  The tool
 * bar reloads all tabs, or opens new ones.  A window without
 * tabs shows how to open some.  ltdiff ends when its last window is
 * closed.
 */
public class DiffWindow extends JFrame
{
  /** The open windows, the most recently active first. */
  private static final List<DiffWindow> WINDOWS = new CopyOnWriteArrayList<>();

  /** How far the mouse must move before a tab is dragged. */
  private static final int DRAG_START = 8;

  private final JTabbedPane _tabs =
    new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);

  /** Shown instead of the tabs until there is one. */
  private final JLabel _hint =
    new JLabel(Differencer.label("label.no_files",
                                 "Choose files or directories to compare " +
                                 "with the folder button."),
               SwingConstants.CENTER);

  public DiffWindow()
  {
    super("ltdiff");
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    getContentPane().add(new ToolBar(), BorderLayout.NORTH);
    getContentPane().add(_hint, BorderLayout.CENTER);

    _tabs.addChangeListener(event -> updateTitle());
    TabDragger dragger = new TabDragger();
    _tabs.addMouseListener(dragger);
    _tabs.addMouseMotionListener(dragger);

    JComponent root = getRootPane();
    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).
      put(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK),
          "close-tab");
    root.getActionMap().put("close-tab", new AbstractAction()
      {
        public void actionPerformed(ActionEvent event)
        {
          Differencer panel = selected();
          if (panel != null) closeTab(panel);
        }
      });

    addWindowListener(new WindowAdapter()
      {
        public void windowActivated(WindowEvent event)
        {
          WINDOWS.remove(DiffWindow.this);
          WINDOWS.add(0, DiffWindow.this);
        }

        public void windowClosed(WindowEvent event)
        {
          WINDOWS.remove(DiffWindow.this);
          if (WINDOWS.isEmpty()) System.exit(0);
        }
      });
    WINDOWS.add(0, this);
  }

  /**
   * Sizes the window for its tabs, which want two texts of 80 columns side
   * by side and as much height as there is, and shows it with its first
   * tab selected.  A window without tabs gets the same size.  It is
   * centered at the top of the screen, within the room that panels and
   * task bars leave.  Once shown, the window keeps its size: tabs opened
   * later fit in.
   */
  public void open()
  {
    if (_tabs.getTabCount() > 0)
      _tabs.setSelectedIndex(0);
    else                        // as big as a tab would make it
      {
        JTabbedPane probe =
          new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        probe.addTab("ltdiff", new Differencer());
        _hint.setPreferredSize(probe.getPreferredSize());
      }
    pack();
    Rectangle screen = usableScreen();
    Dimension size = getSize();
    setSize(Math.min(screen.width, size.width),
            Math.min(screen.height, size.height));
    setLocation(screen.x + (screen.width - getWidth()) / 2, screen.y);
    setVisible(true);
  }

  /** The part of this window's screen that panels and task bars leave. */
  private Rectangle usableScreen()
  {
    GraphicsConfiguration config = getGraphicsConfiguration();
    Rectangle screen = config.getBounds();
    Insets taken = getToolkit().getScreenInsets(config);
    screen.x += taken.left;
    screen.y += taken.top;
    screen.width -= taken.left + taken.right;
    screen.height -= taken.top + taken.bottom;
    return screen;
  }

  /** Adds panel as the last tab, and selects it. */
  public void addTab(Differencer panel)
  {
    insertTab(panel, _tabs.getTabCount());
  }

  private void insertTab(Differencer panel, int index)
  {
    if (_hint.getParent() != null)      // the first tab replaces the hint
      {
        getContentPane().remove(_hint);
        getContentPane().add(_tabs, BorderLayout.CENTER);
        getContentPane().revalidate();
        getContentPane().repaint();
      }
    _tabs.insertTab(panel.getTabTitle(), null, panel, panel.getTabTip(),
                    index);
    _tabs.setTabComponentAt(index, new TabLabel(panel));
    _tabs.setSelectedIndex(index);
  }

  /** Closes the tab of panel, and the window with its last tab. */
  public void closeTab(Differencer panel)
  {
    _tabs.remove(panel);
    if (_tabs.getTabCount() == 0) dispose();
  }

  /** How many tabs this window has. */
  public int getTabCount() { return _tabs.getTabCount(); }

  /** Selects the tab at index. */
  public void selectTab(int index) { _tabs.setSelectedIndex(index); }

  /** The comparison in the selected tab, or null. */
  public Differencer selected()
  {
    return (Differencer)_tabs.getSelectedComponent();
  }

  /** Shows the new title of panel's tab, as the files it compares changed. */
  public void titleChanged(Differencer panel)
  {
    int index = _tabs.indexOfComponent(panel);
    if (index < 0) return;
    _tabs.setTitleAt(index, panel.getTabTitle());
    _tabs.setToolTipTextAt(index, panel.getTabTip());
    ((TabLabel)_tabs.getTabComponentAt(index)).update();
    updateTitle();
  }

  private void updateTitle()
  {
    Differencer panel = selected();
    setTitle(panel == null ? "ltdiff" : "ltdiff: " + panel.getTabTitle());
  }

  /** Shows every open tab, and the tool bars, in the configured colors. */
  static void recolorAll()
  {
    for (DiffWindow window : WINDOWS)
      {
        for (int i = 0; i < window._tabs.getTabCount(); i++)
          ((Differencer)window._tabs.getComponentAt(i)).applyColors();
        window.repaint();
      }
  }

  /**
   * The icon of the colors button: four stripes in the configured colors
   * for added, deleted, moved and renamed text.
   */
  private static class ColorsIcon implements Icon
  {
    private static final int SIZE = 16;
    private static final Highlight[] SHOWN =
      { Highlight.ADD, Highlight.DELETE, Highlight.MOVE, Highlight.RENAME };

    public int getIconWidth() { return SIZE; }

    public int getIconHeight() { return SIZE; }

    public void paintIcon(Component component, Graphics graphics, int x, int y)
    {
      Configuration configuration = Configuration.get();
      int stripe = (SIZE - 2) / SHOWN.length;
      for (int i = 0; i < SHOWN.length; i++)
        {
          graphics.setColor(configuration.getColor(SHOWN[i]));
          graphics.fillRect(x + 1 + i * stripe, y + 1, stripe, SIZE - 2);
        }
      graphics.setColor(Color.darkGray);
      graphics.drawRect(x, y, SHOWN.length * stripe + 1, SIZE - 1);
    }
  }

  /**
   * The ltdiff window at point on the screen, the most recently active
   * one if several overlap there; null if there is none.
   */
  private static DiffWindow windowAt(Point point)
  {
    for (DiffWindow window : WINDOWS)
      if (window.isShowing() &&
          (window.getExtendedState() & Frame.ICONIFIED) == 0 &&
          window.getBounds().contains(point))
        return window;
    return null;
  }

  /** The index of the tab at point on the screen, or -1. */
  private int tabAt(Point point)
  {
    Point local = new Point(point);
    SwingUtilities.convertPointFromScreen(local, _tabs);
    return _tabs.indexAtLocation(local.x, local.y);
  }

  /**
   * Moves the tab at index to where it was dropped, at point on the
   * screen: onto another tab of this window or of another one, onto
   * another window, or outside of them all into a new window.
   */
  private void drop(int index, Point point)
  {
    Differencer panel = (Differencer)_tabs.getComponentAt(index);
    DiffWindow target = windowAt(point);
    if (target == this)
      {
        int to = tabAt(point);
        if (to < 0 || to == index) return;  // not on another tab
        _tabs.remove(index);
        insertTab(panel, to);
      }
    else if (target != null)
      {
        int to = target.tabAt(point);
        _tabs.remove(index);
        target.insertTab(panel, to < 0 ? target._tabs.getTabCount() : to);
        target.toFront();
        if (_tabs.getTabCount() == 0) dispose();
      }
    else if (_tabs.getTabCount() == 1)
      setLocation(point.x - 40, point.y - 20);  // as dragging the window
    else
      {
        _tabs.remove(index);
        DiffWindow window = new DiffWindow();
        window.addTab(panel);
        window.setSize(getSize());
        window.setLocation(point.x - 40, point.y - 20);
        window.setVisible(true);
      }
  }

  /** Drags a tab, showing its name at the mouse, and drops it. */
  private class TabDragger extends MouseAdapter
  {
    private int _index = -1;
    private Point _start;
    private JWindow _ghost;

    public void mousePressed(MouseEvent event)
    {
      if (!SwingUtilities.isLeftMouseButton(event)) return;
      _index = _tabs.indexAtLocation(event.getX(), event.getY());
      _start = event.getPoint();
    }

    public void mouseDragged(MouseEvent event)
    {
      if (_index < 0) return;
      if (_ghost == null)
        {
          if (_start.distance(event.getPoint()) < DRAG_START) return;
          _ghost = ghost(_tabs.getTitleAt(_index));
        }
      Point point = event.getLocationOnScreen();
      _ghost.setLocation(point.x + 12, point.y + 12);
    }

    public void mouseReleased(MouseEvent event)
    {
      int index = _index;
      _index = -1;
      if (_ghost == null) return;
      _ghost.dispose();
      _ghost = null;
      drop(index, event.getLocationOnScreen());
    }

    /** A small window with the name of the dragged tab. */
    private JWindow ghost(String title)
    {
      JWindow ghost = new JWindow(DiffWindow.this);
      JLabel label = new JLabel(title);
      label.setOpaque(true);
      label.setBackground(new Color(255, 255, 225));
      label.setBorder(BorderFactory.createCompoundBorder
                      (BorderFactory.createLineBorder(Color.gray),
                       BorderFactory.createEmptyBorder(2, 6, 2, 6)));
      ghost.getContentPane().add(label);
      ghost.setFocusableWindowState(false);
      ghost.pack();
      ghost.setVisible(true);
      return ghost;
    }
  }

  /** The name of a tab and a button that closes it. */
  private class TabLabel extends JPanel
  {
    private final Differencer _panel;
    private final JLabel _title = new JLabel();

    TabLabel(Differencer panel)
    {
      super(new FlowLayout(FlowLayout.LEFT, 4, 0));
      _panel = panel;
      setOpaque(false);
      add(_title);
      JButton close = new JButton(UIManager.getIcon("InternalFrame.closeIcon"));
      close.setToolTipText(Differencer.label("action.close_tab", "Close tab") +
                           " (Ctrl+W)");
      close.setMargin(new Insets(0, 0, 0, 0));
      close.setBorderPainted(false);
      close.setContentAreaFilled(false);
      close.setFocusable(false);
      close.addActionListener(event -> closeTab(_panel));
      add(close);
      update();
    }

    void update() { _title.setText(_panel.getTabTitle()); }
  }

  /**
   * Buttons that reload every tab, open new tabs, choose the highlight
   * colors, and end ltdiff.
   */
  private class ToolBar extends JToolBar
  {
    ToolBar()
    {
      // Each tab has a button of its own that reloads just its pair.
      addIcon(Differencer.label("action.reload_all", "Reload all pairs"),
              new ImageIcon(Differencer.class.getResource("images/reload.gif")),
              event -> reloadAll());
      // The look and feel's open-folder icon; no fitting image is bundled.
      addIcon(Differencer.label("action.choose_files",
                                "Choose files to compare"),
              UIManager.getIcon("Tree.openIcon"),
              event -> Differencer.chooseAndOpen(DiffWindow.this));
      addIcon(Differencer.label("action.colors", "Highlight colors"),
              new ColorsIcon(),
              event -> new ColorsDialog(DiffWindow.this).setVisible(true));
      add(Box.createHorizontalGlue());  // the exit button at the very right
      // Ends ltdiff, and so git difftool, however many windows are open.
      addIcon(Differencer.label("action.exit_all",
                                "Close all windows and exit"),
              UIManager.getIcon("InternalFrame.closeIcon"),
              event -> System.exit(0));
    }

    private void addIcon(String tip, Icon icon, ActionListener listener)
    {
      JButton button = (icon != null) ? new JButton(icon) : new JButton(tip);
      button.addActionListener(listener);
      button.setToolTipText(tip);
      add(button);
    }

    /** Reads the files of every tab of this window again. */
    private void reloadAll()
    {
      for (int i = 0; i < _tabs.getTabCount(); i++)
        ((Differencer)_tabs.getComponentAt(i)).showDifference();
    }
  }
}
