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

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.BeanInfo;
import java.beans.EventSetDescriptor;
import java.beans.MethodDescriptor;
import java.beans.PropertyChangeListener;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;
import java.beans.VetoableChangeListener;

public class DifferencerBeanInfo extends SimpleBeanInfo
{
  private final static Class<?>
    beanClass = de.allerton.ltdiff.compare.Differencer.class,
    customizerClass = de.allerton.ltdiff.compare.DifferencerCustomizer.class;

  /*
   * A PropertyDescriptor allows bean implementors to provide additional
   * information on each of their parameters, beyond the low-level type
   * information provided by the java.lang.reflect.Mthod class.
   * Expose 2 properties, the foreground and background colors of the
   * component, and use a custom property editor. This method should
   * return null if the information should be obtained by automatic analysis.
   * @return an array of PropertyDescriptors describing the editable
   * properties supported by this bean.
   */
  public PropertyDescriptor[] getPropertyDescriptors()
  {
    try
      {
        PropertyDescriptor background =
          new PropertyDescriptor("background", beanClass);
        PropertyDescriptor foreground =
          new PropertyDescriptor("foreground", beanClass);
        PropertyDescriptor insert_color =
          new PropertyDescriptor("insertColor", beanClass);
        PropertyDescriptor delete_color =
          new PropertyDescriptor("deleteColor", beanClass);
        PropertyDescriptor copy_color =
          new PropertyDescriptor("copyColor", beanClass);
        PropertyDescriptor multi_copy_color =
          new PropertyDescriptor("multipleCopyColor", beanClass);
        PropertyDescriptor up_sequence_color =
          new PropertyDescriptor("upSequenceColor", beanClass);
        background.setBound(true);
        foreground.setBound(true);
        insert_color.setBound(true);
        delete_color.setBound(true);
        copy_color.setBound(true);
        multi_copy_color.setBound(true);
        up_sequence_color.setBound(true);
        //      background.setConstrained(true);
        //      foreground.setConstrained(true);
        //      insert_color.setConstrained(true);
        //      delete_color.setConstrained(true);
        //      copy_color.setConstrained(true);
        //      multi_copy_color.setConstrained(true);
        //      up_sequence_color.setConstrained(true);

        // point to custom property editor
        //      background.setPropertyEditorClass(customizerClass);
        //      foreground.setPropertyEditorClass(customizerClass);
        //      insert_color.setPropertyEditorClass(customizerClass);
        //      delete_color.setPropertyEditorClass(customizerClass);
        //      copy_color.setPropertyEditorClass(customizerClass);
        //      multi_copy_color.setPropertyEditorClass(customizerClass);
        //      up_sequence_color.setPropertyEditorClass(customizerClass);

        PropertyDescriptor propDesc[] = {background, foreground,
                                         insert_color, delete_color,
                                         copy_color, multi_copy_color,
                                         up_sequence_color};
        return propDesc;
      }
    catch (java.beans.IntrospectionException e)
      {
        return null;
      }
  }

  /* The default property index is the index of the property that will
   * most commonly be initially chosen for update by humans who are
   * customizing the bean.  This method should return -1 if there is
   * no default property.
   */
  public int getDefaultPropertyIndex()
  {
    // The index of the "foreground" property in the PropertyDescriptor array
    return 1;
  }

  /*
   * An EventSetDescriptor describes the kinds of events fired by this
   * bean.  This method should return null if the information should be
   * obtained by automatic analysis.
   */
  public EventSetDescriptor[] getEventSetDescriptors()
  {
    // specify the text labels used in event dialogs and pulldowns
    try
      {
        EventSetDescriptor changes =
          new EventSetDescriptor(beanClass,         // class firing event
                                 "propertyChange",  // event name
                                                    // (programmatic)
                                 PropertyChangeListener.class,
                                 "propertyChange"); // method to call on
                                                    // delivery

        // listener interface
        changes.setDisplayName("bound property change");

        EventSetDescriptor vetos =
          new EventSetDescriptor(beanClass,
                                 "vetoableChange",
                                 VetoableChangeListener.class,
                                 "vetoableChange");
        vetos.setDisplayName("constrained property change");

        EventSetDescriptor[] rv = {changes, vetos};
        return rv;
      }
    catch (Exception e)
      {
        return null;
      }
  }

  /*
   * The default event is the event most commonly used by humans when using
   * the bean.  This method should return -1 if there is no default event.
   */
  public int getDefaultEventIndex()
  {
    // the index of the default event in the EventSetDescriptor array
    return 0;
  }

  /*
   * A BeanDescriptor provides overall information about the bean, such as
   * its display name, customizer, etc.
   */
  public BeanDescriptor getBeanDescriptor()
  {
    BeanDescriptor descriptor = new BeanDescriptor(beanClass, customizerClass);
    descriptor.setValue("hidden-state", Boolean.TRUE);
    return descriptor;
  }

  /*
   * A MethodDescriptor describes an externally visible method supported
   * by a bean.  This method should return null if the information should
   * be obtained by automatic analysis.
   */
  public MethodDescriptor[] getMethodDescriptors()
  {
    return null;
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
        Image img = loadImage("DifferencerIcon16.gif");
        return img;
      case BeanInfo.ICON_MONO_16x16:
      case BeanInfo.ICON_MONO_32x32:
      case BeanInfo.ICON_COLOR_32x32:
      default:
        return null;
      }
  }
}
