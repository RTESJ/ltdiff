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

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.Serializable;
import java.util.Enumeration;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;

import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeCellRenderer;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

import de.allerton.ltdiff.util.FileLister;
import de.allerton.ltdiff.util.Lister;

/**
 * This software is Copyrighted by James J. Hunt.  All unauthorized
 * use, including but not limited to decompilation, modification, and
 * resell are prohibited without written permission from the author.
 * Please refer to the license agreement for further details.
 * <P>
 * @author James J. Hunt
 */
public class ListerTree extends JTree implements Serializable, ActionListener
{
  private ResourceBundle _bundle =
    ResourceBundle.getBundle("de.allerton.ltdiff.Resources");
  private Lister _lister;

  public ListerTree() { this(null); }

  public ListerTree(Lister lister)
  {
    _lister = lister;
    setModel(new Model(lister));
    setCellRenderer(new CellRenderer());
    setForeground(getForeground());
    setBackground(getBackground());
  }

  public void setForeground(Color value)
  {
    CellRenderer renderer = (CellRenderer)getCellRenderer();
    if (renderer != null) renderer.setForeground(value);
    super.setForeground(value);
  }

  public void setBackground(Color value)
  {
    CellRenderer renderer = (CellRenderer)getCellRenderer();
    if (renderer != null) renderer.setBackground(value);
    super.setBackground(value);
  }

  private transient Node _pick = null;
  public Node getPick() { return _pick; }
  public void setPick(Node pick) { _pick = pick; repaint(); }

  public Lister getLister() { return _lister; }

  public void setLister(Lister lister)
  {
    Model model = (Model)getModel();
    model.setRoot(new Node(null, lister));
    _lister = lister;
    setModel(model);
  }

  /**
   * Action event received
   */
  public void actionPerformed(ActionEvent event)
  {
    String command = event.getActionCommand();
    _lister.setRoot(command);
    setLister(_lister);
    setSelectionRow(0);
  }

  static class Window_Listener extends WindowAdapter
  {
    public void windowClosing(WindowEvent event) { System.exit(0); }
  }

  /*
   * Font used if the string to be displayed isn't a font.
   */
  static protected Font defaultFont;

  /*
   * Color to use for the background when selected.
   */
  static protected final Color SelectedBackgroundColor = Color.yellow;
  //new Color(0, 0, 128);

  static
  {
    try { defaultFont = new Font("SansSerif", 0, 12); }
    catch (Exception e) {}
  }

  public TreePath getSelectionPath()
  {
    TreePath path = super.getSelectionPath();
    if (path == null) path = getPathForRow(0);
    return path;
  }

  public void mkdir(String name)
  {
    TreePath path = getSelectionPath();
    if (path != null)
      {
        Node last = (Node)path.getLastPathComponent();
        File parent = ((FileLister)last.getLister()).getFile();
        File directory = new File(parent, name);
        directory.mkdir();
        refresh();
      }
  }

  public void refresh()
  {
    TreePath old_path = getSelectionPath();
    _lister.refresh();
    setModel(new Model(_lister));
    TreePath new_path = getSelectionPath();
    Node last = (Node)new_path.getLastPathComponent();
    for (int i = 1, limit = old_path.getPathCount(); i < limit; i++)
      {
        String child_name = ((Node)old_path.getPathComponent(i)).getName();
        expandPath(new_path);
        if (null == (last = (Node)last.getChild(child_name))) break;
        new_path = new_path.pathByAddingChild(last);
      }
    expandPath(new_path);
    setSelectionPath(new_path);
  }

  private Node makeNode(Lister lister)
  {
    return new Node(null, lister);
  }

  public class Node implements TreeNode
  {
    private TreeNode _parent;
    private Lister _lister;

    /**
     * Creates a new Node with the specified parent node and Lister
     * that lists children nodes.
     * @param parent The parent node. A value of null indicates that this node
     *    is the root node of a tree.
     * @param lister The lister that lists children nodes. A value of null
     *    indicates that this node does not allow children.
     */
    protected Node(TreeNode parent, Lister lister)
    {
      _parent = parent;
      _lister = lister;
    }

    /*
     * Returns the underlying Lister object.
     */
    Lister getLister() { return _lister; }

    /**
     * Returns the children of the reciever as an Enumeration.
     */
    public Enumeration<Node> children()
    {
      return new NodeEnumeration(this,
                                 (_lister != null) ? _lister.expand() : null);
    }

    private class NodeEnumeration implements Enumeration<Node>
    {
      private TreeNode _parent;
      private Enumeration<? extends Lister> _listerEnumeration;

      private NodeEnumeration() {}

      NodeEnumeration(TreeNode parent,
                      Enumeration<? extends Lister> listerEnumeration)
      {
        _parent = parent;
        _listerEnumeration = listerEnumeration;
      }

      public boolean hasMoreElements()
      {
        return
          (_listerEnumeration != null) && _listerEnumeration.hasMoreElements();
      }

      public Node nextElement()
      {
        if (!hasMoreElements())
          throw new NoSuchElementException();
        else
          return new Node(Node.this, _listerEnumeration.nextElement());
      }
    }

    /**
     * Returns true if the receiver allows children.
     */
    public boolean getAllowsChildren() { return !isLeaf(); }

    /**
     * Returns the child <code>TreeNode</code> at index
     * <code>childIndex</code>.
     */
    public TreeNode getChildAt(int index)
    {
      return new Node(Node.this, _lister.getChildAt(index));
    }

    public TreeNode getChild(String name)
    {
      if (name == null) return null;
      else
        {
          for (int count = 0, limit = getChildCount(); count < limit; count++)
            {
              Lister next = _lister.getChildAt(count);
              if (name.equals(next.getName())) return new Node(this, next);
            }
          return null;
        }
    }

    public String getName() { return _lister.getName(); }

    /**
     * Returns the number of children <code>TreeNode</code>s the receiver
     * contains.
     */
    public int getChildCount() { return _lister.getChildCount(); }

    /**
     * Returns the index of <code>node</code> in the receivers children.
     * If the receiver does not contain <code>node</code>, -1 will be
     * returned.
     */
    public int getIndex(TreeNode node)
    {
      if (null == node) return -1;
      else if (!equals(node.getParent())) return -1; // not child
      else
        {
          Lister other = ((Node)node).getLister();
          for (int count = 0, limit = getChildCount(); count < limit; count++)
            if (other.equals(_lister.getChildAt(count))) return count;
          return -1;
        }
    }

    /**
     * Returns the parent <code>TreeNode</code> of the receiver.
     */
    public TreeNode getParent() { return _parent; }

    /**
     * Returns true if the receiver is a leaf.
     */
    public boolean isLeaf()
    {
      return (_lister == null) || !_lister.isExpandable();
    }

    public String toString()
    {
      return _lister.getName();
    }

    public boolean equals(Object value)
    {
      if (super.equals(value)) return true;
      else if (value instanceof Node)
        {
          Lister other_lister = ((Node)value)._lister;
          TreeNode other_parent = ((Node)value)._parent;

          return (((_lister == null) ?
                   (other_lister == null) :
                   _lister.equals(other_lister)) &&
                  ((_parent == null) ?
                   (other_parent == null) :
                   _parent.equals(other_parent)));
        }
      else return false;
    }
  }

  private class Model extends DefaultTreeModel
  {
    /**
     * Creates a new instance of Model with newRoot set
     * to the root of this model.
     */
    public Model(TreeNode newRoot) { super(newRoot, true); }

    public Model(Lister lister)
    {
      super(makeNode(lister), true);
    }

    /**
     * Subclassed to message setString() to the changed path item.
     */
    public void valueForPathChanged(TreePath path, Object newValue)
    {
      /* Update the user object. */
      DefaultMutableTreeNode node =
        (DefaultMutableTreeNode)path.getLastPathComponent();
      Object data = node.getUserObject();
      // We may want to update properties of data here, e.g.
      // how the data is to be displayed.

      /* Since we've changed how the data is to be displayed, message
         nodeChanged. */
      nodeChanged(node);
    }
  }

  private class CellRenderer
    extends SelectableLabel implements TreeCellRenderer
  {
    /**
     * This is messaged from JTree whenever it needs to get the size
     * of the component or it wants to draw it.
     * This attempts to set the font based on value, which will be
     * a TreeNode.
     */
    public Component
      getTreeCellRendererComponent(JTree tree, Object value,
                                   boolean selected, boolean expanded,
                                   boolean leaf, int row, boolean hasFocus)
    {
      // Determine Lister from value.
      Lister lister = ((Node)value).getLister();
      boolean is_pick = (value != null) && value.equals(_pick);
      if (leaf)                 setIcon(lister.getLeafIcon(is_pick));
      else if (expanded)        setIcon(lister.getOpenedIcon(is_pick));
      else                      setIcon(lister.getClosedIcon(is_pick));
      // Set the text.
      setText(lister.getName());

      // Set the font.
      // setFont(defaultFont);

      // Update the selected flag for the next paint.
      setSelected(selected);

      return this;
    }

    public void updateUI()
    {
      Color foreground = getForeground();
      Color background = getBackground();
      super.updateUI();
      this.setForeground(foreground);
      this.setBackground(background);
    }
  }
}
