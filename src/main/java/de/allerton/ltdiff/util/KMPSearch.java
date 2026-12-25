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

/**
 * This class implements an algorithm for a fast linear search of a
 * character sequence in a text. It is based on the algorithm of
 * Knuth/Morris/Pratt (KMP); see:
 * Knuth, D.E., Morris, J.H., Pratt, V.R. (1977): Fast Pattern Matching
 * in Strings. SIAM Journal on Computing, 6:323-350.
 * The Boyer/Moore is useful for alphabets with a small range of characters
 * (such as ISO Latin-8859 with 256 characters), but problematic for huge
 * character sets such as unicode with 65536 characters. Therefore, we
 * prefer KMP. For more information on Boyer/Moore, see:
 * Boyer, R.S. and Moore, S.j. (1977): A Fast String Searching Algorithm.
 * CACM, 20(10):762-772.
 */
public class KMPSearch
{
  /*
   * The serach pattern.
   */
  private String p;

  /*
   * The length of the search string.
   */
  private int m;

  /*
   * If true, ignore case.
   */
  private boolean ignore_case;

  /*
   * A series of indices used to move the search string over the text.
   */
  private int[] d;

  private KMPSearch() {}

  /**
   * Prepares string search for the specified search string.
   * @param p The search pattern to be matched.
   * @param ignore_case If true, ignore case.
   * @exception NullPointerException If p equals null.
   * @exception IllegalArgumentException If (p.length() == 0).
   */
  public KMPSearch(String p, boolean ignore_case)
  {
    if (p == null)
      throw new NullPointerException("p");
    if ((m = p.length()) == 0)
      throw new IllegalArgumentException("p.length() == 0");
    if (ignore_case)
      p = p.toLowerCase();
    this.p = p;
    this.ignore_case = ignore_case;
    d = new int[m];
    int j = 0; int k = -1; d[0] = -1;
    while (j < m - 1)
      {
        while ((k >= 0) && (p.charAt(j) != p.charAt(k)))
          k = d[k];
        j++; k++;
        if (p.charAt(j) == p.charAt(k))
          d[j] = d[k];
        else
          d[j] = k;
      }
  }

  /**
   * This method actually performs the search on a given text starting
   * at any position.
   * @param s The string to perform the search on.
   * @param i The position where to start in the text.
   * @return The first position where the search string is found, or -1,
   *    if the search string is not found.
   */
  public int find(String s, int i)
  {
    int n; // length of the text
    if ((s == null) || ((n = s.length()) < m) || (i >= n))
      return -1;
    if (i < 0)
      i = 0;
    int j = 0;
    if (ignore_case)
      while ((j < m) && (i < n))
        {
          while ((j >= 0) &&
                 (Character.toLowerCase(s.charAt(i)) != p.charAt(j)))
            j = d[j];
          i++; j++;
        }
    else
      while ((j < m) && (i < n))
        {
          while ((j >= 0) && (s.charAt(i) != p.charAt(j)))
            j = d[j];
          i++; j++;
        }
    return (j == m) ? i - m : -1;
  }

  /**
   * A simple command line interface to test this class.
   */
  public static void main(String argv[]) throws java.io.IOException
  {
    String p,s;
    java.io.BufferedReader in =
      new java.io.BufferedReader(new java.io.InputStreamReader(System.in));
    System.out.println("Search test");
    System.out.println();
    System.out.println("Enter search string:");
    System.out.flush();
    p = in.readLine();
    KMPSearch search = new KMPSearch(p, false);
    System.out.println("p = " + search.p);
    System.out.println("m = " + search.m);
    System.out.print("d = [" + search.d[0]);
    for (int j = 1; j < search.m; j++)
      System.out.print(", " + search.d[j]);
    System.out.println("]");
    System.out.println("Enter some text:");
    System.out.flush();
    s = in.readLine();
    System.out.println("s = " + s);
    System.out.println("Starting search...");
    for (int i = 0; i >= 0;)
      {
        i = search.find(s, i);
        if (i >= 0)
          {
            System.out.println("'" + search.p + "'" +
                               " found at position " + i);
            i++;
          }
      }
    System.out.println("Done.");
    System.out.flush();
  }
}
