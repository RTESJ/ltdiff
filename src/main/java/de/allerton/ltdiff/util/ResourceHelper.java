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

package de.allerton.ltdiff.util;

import java.awt.Image;
import java.awt.Toolkit;
import java.awt.image.ImageProducer;
import java.net.URL;

public class ResourceHelper
{
  static String MODE_PREFIX = "MODE_LABEL.";

  /** The folder of the resources of the application. */
  private static final String RESOURCES = "/de/allerton/ltdiff/";

  /**
   * This is a utility method to help in loading icon images.
   * It takes the name of a resource file of the application and loads
   * an image object from that file.  Typically images will be GIFs.
   * <p>
   * @param resourceName  A pathname relative to the resources of the
   *            de.allerton.ltdiff package.  For example, "wombat.gif".
   * @return  an image object.  May be null if the load failed.
   */
  public static Image loadImage(String resourceName)
  {
    try
      {
        URL url = ResourceHelper.class.getResource(RESOURCES + resourceName);
        Toolkit tool_kit = java.awt.Toolkit.getDefaultToolkit();
        return tool_kit.createImage((ImageProducer)url.getContent());
      }
    catch (Exception ex) { return null; }
  }
}
