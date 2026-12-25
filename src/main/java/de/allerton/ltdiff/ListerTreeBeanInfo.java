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

import java.awt.Image;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;
import java.util.ResourceBundle;

import de.allerton.ltdiff.util.ResourceHelper;

/**
 * This class customizes how the Bean is to appear in a builder.
 * It defines properties, methods, and events, with display names and
 * short help.
 */

public class ListerTreeBeanInfo extends SimpleBeanInfo
{
  protected ResourceBundle _bundle =
    ResourceBundle.getBundle("de.allerton.ltdiff.Resources");

  public PropertyDescriptor[] getPropertyDescriptors()
  {
    PropertyDescriptor descriptor[] = null;

    try
      {
        Class<?> classParent = javax.swing.JTree.class;
        Class<?> classSelf = ListerTree.class;

        BeanInfo info = Introspector.getBeanInfo(classParent);
        PropertyDescriptor parent_descriptor[] = info.getPropertyDescriptors();
        int index = parent_descriptor.length;

        // The root is not a property of the tree: it is set on the Lister.
        descriptor = new PropertyDescriptor[index + 1];
        System.arraycopy(parent_descriptor, 0, descriptor, 0, index);

        descriptor[index + 0] = new PropertyDescriptor("lister", classSelf);

        // Populate property descriptors
        descriptor[index + 0].
          setDisplayName(_bundle.getString("tree.bean.lister.label"));
        descriptor[index + 0].
          setShortDescription(_bundle.getString("tree.bean.lister.short"));
       }
    catch (IntrospectionException exception)
      {
        System.out.println(_bundle.getString("error.message.introspection") +
                                             ": " + exception.getMessage());
      }

    return descriptor;
  }

  /*
   * A bean icon is an image object that can be used to represent the bean
   * in toolboxes, toolbars, etc. Beans are not required to provide icons
   * and may return null if a default icon should be used.  There are four
   * types of icons supported: 16x16 color, 32x32 color, 16x16 mono, and
   * 32x32 mono.  If only one of the four types is supported, it should be
   * 16x16 color. It is recommended that icons have a transparent background
   * so they can be rendered onto an existing background.
   */
  public Image getIcon(int icon_type)
  {
    switch (icon_type)
      {
      case BeanInfo.ICON_COLOR_16x16:
        return ResourceHelper.loadImage("ListerTreeIconColor16.gif");
      case BeanInfo.ICON_COLOR_32x32:
        return ResourceHelper.loadImage("ListerTreeIconColor32.gif");
      case BeanInfo.ICON_MONO_16x16:
        return ResourceHelper.loadImage("ListerTreeIconMono16.gif");
      case BeanInfo.ICON_MONO_32x32:
        return ResourceHelper.loadImage("ListerTreeIconMono32.gif");
      default:
        return null;
      }
  }
}
