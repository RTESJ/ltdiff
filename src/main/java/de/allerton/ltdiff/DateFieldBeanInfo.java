/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package.         *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1997--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/DateFieldBeanInfo.java.rca $
 * $Revision: 1.11 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:33 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff;

import java.awt.Image;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;
import java.util.ResourceBundle;

import de.allerton.ltdiff.util.ResourceHelper;

public class DateFieldBeanInfo extends SimpleBeanInfo
{
  ResourceBundle _bundle =
    ResourceBundle.getBundle("de.allerton.ltdiff.Resources");

  public PropertyDescriptor[] getPropertyDescriptors()
  {
    PropertyDescriptor pd[] = null;

    try
      {
        Class<?> classParent = javax.swing.JPanel.class;
        Class<?> classSelf = DateField.class;

        BeanInfo bi = Introspector.getBeanInfo(classParent);
        PropertyDescriptor pdParent[] = bi.getPropertyDescriptors();
        int index = pdParent.length;

        pd = new PropertyDescriptor[index + 1];
        System.arraycopy(pdParent, 0, pd, 0, index);

        pd[index + 0] = new PropertyDescriptor("Time", classSelf);

        // Populate property descriptors
        pd[index + 0].setDisplayName(_bundle.
                                     getString("date.bean.time.label"));
        pd[index + 0].setShortDescription(_bundle.
                                          getString("date.bean.time.short"));
        pd[index + 0].setHidden(true);
      }
    catch (IntrospectionException exception)
      {
        System.out.println(_bundle.getString("error.message.introspection") +
                                             ": " + exception.getMessage());
      }

    return pd;
  }

  public Image getIcon(int iconKind)
  {
    Image image = null;

    switch (iconKind)
      {
      case BeanInfo.ICON_COLOR_16x16:
        image = ResourceHelper.loadImage("DateFieldIconColor16.gif");
        break;
      case BeanInfo.ICON_COLOR_32x32:
        image = ResourceHelper.loadImage("DateFieldIconColor32.gif");
        break;
      case BeanInfo.ICON_MONO_16x16:
        image = ResourceHelper.loadImage("DateFieldIconMono16.gif");
        break;
      case BeanInfo.ICON_MONO_32x32:
        image = ResourceHelper.loadImage("DateFieldIconMono32.gif");
        break;
      default:
        break;
      }

    return image;
  }
}
