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
import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;
import java.util.ResourceBundle;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EtchedBorder;

import de.allerton.ltdiff.util.Constrain;

/**
 * A bean for entering date information.
 *
 * @author James J. Hunt
 */
public class DateField extends JPanel implements java.io.Serializable
{
  // Attributes
  private ResourceBundle _bundle;
  private Calendar calendar;

  private String[] _day_list;
  private String[] _hour_list;
  private String[] _minute_list;
  private String[] _second_list;

  /**
   * Default constructor
   */
  public DateField()
  {
    _bundle = ResourceBundle.getBundle("de.allerton.ltdiff.Resources");

    calendar = Calendar.getInstance();
    _day_list = make_number_list(calendar.getMinimum(Calendar.DAY_OF_MONTH),
                                 calendar.getMaximum(Calendar.DAY_OF_MONTH));
    _hour_list = make_number_list(calendar.getMinimum(Calendar.HOUR_OF_DAY),
                                  calendar.getMaximum(Calendar.HOUR_OF_DAY));
    _minute_list = make_number_list(calendar.getMinimum(Calendar.MINUTE),
                                    calendar.getMaximum(Calendar.MINUTE));
    _second_list = make_number_list(calendar.getMinimum(Calendar.SECOND),
                                    calendar.getMaximum(Calendar.SECOND));
    initObject();
  }

  private String pad_string(String string)
  {
    int length = string.length();
    if (length == 2) return string;
    else return "0" + string;
  }

  private String[] make_number_list(int minimum, int maximum)
  {
    String[] list = new String[1 + maximum - minimum];
    for (int index = 0, value = minimum; value <= maximum; index++, value++)
      list[index] = pad_string(Integer.toString(value));
    return list;
  }

  private JComboBox<String> _day;
  private JLabel _day_label;
  private JLabel _separator_1;
  private JComboBox<String> _month;
  private JLabel _month_label;
  private JLabel _separator_2;
  private JTextField _year;
  private JLabel _year_label;
  private JLabel _time_label;
  private JComboBox<String> _hours;
  private JComboBox<String> _minutes;
  private JComboBox<String> _seconds;

  /**
   * Common instance initialization method is called from constructors and
   * readObject to handle initialization of transient attributes for new
   * instances and deserialized instances
   */
  protected void initObject()
  {
    DateFormatSymbols date_symbols = new DateFormatSymbols();

    setLayout(new GridBagLayout());
    add(_day = new JComboBox<>(_day_list));
    new Constrain(this, _day, 6, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_day_label = new JLabel(_bundle.getString("date.day"),
                                SwingConstants.CENTER));
    new Constrain(this, _day_label, 6, 0, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_month = new JComboBox<>(date_symbols.getShortMonths()));
    new Constrain(this, _month, 7, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_month_label = new JLabel(_bundle.getString("date.month"),
                                  SwingConstants.CENTER));
    new Constrain(this, _month_label, 7, 0, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_year = new JTextField(4));
    _year.setHorizontalAlignment(SwingConstants.RIGHT);
    new Constrain(this, _year, 8, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_year_label = new JLabel(_bundle.getString("date.year"),
                                 SwingConstants.CENTER));
    new Constrain(this, _year_label, 8, 0, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_time_label = new JLabel(_bundle.getString("date.time"),
                                 SwingConstants.CENTER));
    new Constrain(this, _time_label, 0, 0, 5, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_hours = new JComboBox<>(_hour_list));
    new Constrain(this, _hours, 0, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_separator_1 = new JLabel(_bundle.getString("date.time.separator"),
                                  SwingConstants.CENTER));
    new Constrain(this, _separator_1, 1, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  0, 0);
    add(_minutes = new JComboBox<>(_minute_list));
    new Constrain(this, _minutes, 2, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    add(_separator_2 = new JLabel(_bundle.getString("date.time.separator"),
                                  SwingConstants.CENTER));
    new Constrain(this, _separator_2, 3, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  0, 0);
    add(_seconds = new JComboBox<>(_second_list));
    new Constrain(this, _seconds, 4, 1, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 2, 2, 2);
    setBorder(new EtchedBorder());
    setTime(new Date());
  }

  private void set_field(Calendar calender, int field, int index)
  {
    int minimum = calendar.getMinimum(field);
    int maximum = calendar.getMaximum(field);
    int result = index + minimum;
    if (result < minimum) calendar.set(field, minimum);
    else if (result > maximum) calendar.set(field, maximum);
    else calendar.set(field, result);
  }

  private int get_field(Calendar calender, int field)
  {
    int minimum = calendar.getMinimum(field);
    int maximum = calendar.getMaximum(field);
    int value = calendar.get(field);
    if (value < minimum) return 0;
    else if (value > maximum) return maximum - minimum;
    else return value - minimum;
  }

  /**
   * getTime
   * @see #setTime
   */
  public Date getTime()
  {
    calendar.set(Calendar.YEAR, Integer.parseInt(_year.getText()));
    set_field(calendar, Calendar.MONTH, _month.getSelectedIndex());
    set_field(calendar, Calendar.DAY_OF_MONTH, _day.getSelectedIndex());
    set_field(calendar, Calendar.HOUR_OF_DAY, _hours.getSelectedIndex());
    set_field(calendar, Calendar.MINUTE, _minutes.getSelectedIndex());
    set_field(calendar, Calendar.SECOND, _seconds.getSelectedIndex());
    return calendar.getTime();
  }

  /**
   * setTime
   * @param value
   * @see #getTime
   */
  public synchronized void setTime(Date value)
  {
    calendar.setTime(value);
    _year.setText(Integer.toString(calendar.get(Calendar.YEAR)));
    _month.setSelectedIndex(get_field(calendar, Calendar.MONTH));
    _day.setSelectedIndex(get_field(calendar, Calendar.DAY_OF_MONTH));
    _hours.setSelectedIndex(get_field(calendar, Calendar.HOUR_OF_DAY));
    _minutes.setSelectedIndex(get_field(calendar, Calendar.MINUTE));
    _seconds.setSelectedIndex(get_field(calendar, Calendar.SECOND));
  }

  /**
   * Deserialization. Call default read method then common initialization
   */
  private void readObject(ObjectInputStream ois)
    throws ClassNotFoundException, IOException
  {
    ois.defaultReadObject();
    initObject();
  }

  /**
   * Serialization. Call default write method to automatically serialize
   */
  private void writeObject(ObjectOutputStream oos) throws IOException
  {
    oos.defaultWriteObject();
  }

  public static int showDialog(Component parent)
  {
    Frame frame = (parent instanceof Frame ?
                   (Frame)parent :
                   (Frame)SwingUtilities.getAncestorOfClass(Frame.class,
                                                            parent));
    String title = null;

    JDialog dialog = new JDialog(frame, title, true);
    Container contentPane = dialog.getContentPane();
    DateField field = new DateField();

    contentPane.setLayout(new BorderLayout());
    contentPane.add(field, BorderLayout.CENTER);

    dialog.pack();
    dialog.setLocationRelativeTo(parent);

    dialog.show();
    System.out.println(field.getTime());

    return dialog.getDefaultCloseOperation();
  }

  public static void main(String argv[])
  {
    System.exit(showDialog(null));
  }
}
