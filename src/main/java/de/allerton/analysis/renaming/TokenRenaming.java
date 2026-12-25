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

package de.allerton.analysis.renaming;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Predicate;

import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.Difference;

/**
 * Finds renamings from a difference alone, for a language without a symbol
 * table.  The blocks that match in order divide the files into pairs of
 * changed regions, one of the base and one of the variant.  Within each
 * pair, the tokens are aligned so that names align with names and every
 * other token with an equal one.  A name of the base that aligns with a
 * different name of the variant, where the tokens before and after them
 * align as well, is a candidate renaming.
 *
 * A candidate old => new is a renaming when most of the changed places of
 * old align with new, most of those of new align with old, and either old
 * is gone from the variant or new is not in the base.  So a name renamed
 * throughout a file is found; a name replaced by another that both files
 * use elsewhere is a change.  Since scopes are unknown, a name that is
 * renamed in one function and kept in another is found only if the new
 * name is new.
 */
public class TokenRenaming extends Mapping
{
  /** The longest pair of regions aligned, as the product of their lengths. */
  private static final long MAX_ALIGNMENT = 4_000_000L;

  /** The names that are renamed, old => new, in order. */
  private final SortedMap<String, String> _renamed = new TreeMap<>();

  /** The aligned places of the renamings: base and variant atom. */
  private final List<Atom[]> _places = new ArrayList<>();

  private TokenRenaming(String language)
  {
    super(null, null, language);
  }

  /**
   * The renamings of diff between base and variant, where isName tells the
   * names; null if either has no tokens.
   */
  public static TokenRenaming find(Difference diff, ParserResult base,
                                   ParserResult variant,
                                   Predicate<Atom> isName, String language)
  {
    if (base == null || variant == null ||
        base.getChunks() == null || variant.getChunks() == null)
      return null;
    Atom[] from = base.getChunks().getAtoms();
    Atom[] to = variant.getChunks().getAtoms();

    // the aligned names of the changed regions, by old and new name
    Map<String, Map<String, List<Atom[]>>> votes = new HashMap<>();
    int baseEnd = 0, variantEnd = 0;
    for (Difference.Block block = (Difference.Block)diff.getFirst();
         block != null; block = (Difference.Block)block.getNext())
      if (block.isUpBlock())
        {
          Difference.MatchBlock match = (Difference.MatchBlock)block;
          align(from, baseEnd, match.getMatchStartIndex(),
                to, variantEnd, match.getStartIndex(), isName, votes);
          baseEnd = match.getMatchEndIndex();
          variantEnd = match.getEndIndex();
        }
    align(from, baseEnd, from.length, to, variantEnd, to.length,
          isName, votes);

    // who aligns with new, and how often
    Map<String, Integer> newTotals = new HashMap<>();
    for (Map<String, List<Atom[]>> pairs : votes.values())
      for (Map.Entry<String, List<Atom[]>> pair : pairs.entrySet())
        newTotals.merge(pair.getKey(), pair.getValue().size(), Integer::sum);
    Set<String> baseNames = names(from, isName);
    Set<String> variantNames = names(to, isName);

    TokenRenaming result = new TokenRenaming(language);
    for (Map.Entry<String, Map<String, List<Atom[]>>> entry : votes.entrySet())
      {
        String old = entry.getKey();
        int oldTotal = 0;
        String best = null;
        List<Atom[]> places = null;
        for (Map.Entry<String, List<Atom[]>> pair : entry.getValue().entrySet())
          {
            oldTotal += pair.getValue().size();
            if (places == null || pair.getValue().size() > places.size())
              {
                best = pair.getKey();
                places = pair.getValue();
              }
          }
        int count = places.size();
        if (2 * count > oldTotal && 2 * count > newTotals.get(best) &&
            (!variantNames.contains(old) || !baseNames.contains(best)))
          {
            result._renamed.put(old, best);
            result._places.addAll(places);
          }
      }
    result._places.sort(Comparator.comparingInt(place -> place[1].getIndex()));
    return result;
  }

  /**
   * Aligns the base atoms from start to end with the variant atoms from
   * vStart to vEnd, and adds each pair of different names that align to
   * votes.
   */
  private static void align(Atom[] base, int start, int end,
                            Atom[] variant, int vStart, int vEnd,
                            Predicate<Atom> isName,
                            Map<String, Map<String, List<Atom[]>>> votes)
  {
    int n = end - start, m = vEnd - vStart;
    if (n <= 0 || m <= 0 || (long)n * m > MAX_ALIGNMENT) return;

    // the longest common subsequence, from the ends
    int[][] length = new int[n + 1][m + 1];
    for (int i = n - 1; i >= 0; i--)
      for (int j = m - 1; j >= 0; j--)
        length[i][j] = alike(base[start + i], variant[vStart + j], isName)
          ? length[i + 1][j + 1] + 1
          : Math.max(length[i + 1][j], length[i][j + 1]);

    for (int i = 0, j = 0; i < n && j < m;)
      {
        Atom a = base[start + i], b = variant[vStart + j];
        if (alike(a, b, isName) && length[i][j] == length[i + 1][j + 1] + 1)
          {
            if (isName.test(a) && !a.getText().equals(b.getText()) &&
                anchored(base, start + i, variant, vStart + j, isName))
              votes.computeIfAbsent(a.getText(), key -> new HashMap<>())
                .computeIfAbsent(b.getText(), key -> new ArrayList<>())
                .add(new Atom[] { a, b });
            i++;
            j++;
          }
        else if (length[i + 1][j] >= length[i][j + 1]) i++;
        else j++;
      }
  }

  /**
   * Whether the tokens before and after base[i] and variant[j] are alike,
   * as they are where a name is renamed, but seldom where code was
   * rewritten.  The ends of the files are alike.
   */
  private static boolean anchored(Atom[] base, int i, Atom[] variant, int j,
                                  Predicate<Atom> isName)
  {
    for (int side = -1; side <= 1; side += 2)
      {
        int k = i + side, l = j + side;
        boolean baseEnds = k < 0 || k >= base.length;
        boolean variantEnds = l < 0 || l >= variant.length;
        if (baseEnds != variantEnds) return false;
        if (!baseEnds && !alike(base[k], variant[l], isName)) return false;
      }
    return true;
  }

  /** Whether a and b may align: two names, or two equal tokens. */
  private static boolean alike(Atom a, Atom b, Predicate<Atom> isName)
  {
    if (isName.test(a)) return isName.test(b);
    else return a.getType() == b.getType() && a.getText().equals(b.getText());
  }

  /** The texts of the names among atoms. */
  private static Set<String> names(Atom[] atoms, Predicate<Atom> isName)
  {
    Set<String> result = new HashSet<>();
    for (Atom atom : atoms)
      if (isName.test(atom)) result.add(atom.getText());
    return result;
  }

  /** The renamings, old => new. */
  public SortedMap<String, String> getRenamed()
  {
    return Collections.unmodifiableSortedMap(_renamed);
  }

  /** Marks the aligned places of the renamings in difference as renamed. */
  public void insertRenamed(Difference difference)
  {
    Difference.Block block = (Difference.Block)difference.getFirst();
    for (Atom[] place : _places)
      {
        Atom atom = place[1];
        while (block != null && !block.contains(atom))
          block = (Difference.Block)block.getNext();
        if (block == null) return;
        block = block.insertRename(atom, place[0], atom.getText());
      }
  }

  /** Renamings found without a symbol table do not carry over to a merge. */
  public void insertRenamed(Difference difference, Mapping mapping) { }

  public String toString()
  {
    StringBuilder result =
      new StringBuilder("Renaming: (" + getLanguage() + ")");
    for (Map.Entry<String, String> entry : _renamed.entrySet())
      result.append("\n ").append(entry.getKey())
        .append(" => ").append(entry.getValue());
    return result.append("\ndone").toString();
  }
}
