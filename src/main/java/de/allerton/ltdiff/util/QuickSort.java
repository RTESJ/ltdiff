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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/QuickSort.java.rca $
 * $Revision: 1.6 $
 * $Aliases: Thesis_Synch_1,Release_3.2,Release_3.3,Release_3.4,Release_3.4.1,Release_3.4.2,Release_3.4.3,Release_3.5_alpha_0,Release_3.5_alpha_1,Release_3.5_alpha_2,Release_3.5_beta_1,Release_3.9,Release_3.9.1,Release_3.9.2,Release_3.9.3,Release_3.9.4,Release_3.9.5,Release_3.9.6,Release_3.9.7,Release_3.9.8,Release_3.9.9,Release_3.9.10,Release_3.9.13,Release_3.9.14 $
 * $Author: jjh $
 * $Date: Fri Apr 13 03:47:21 2001 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

import java.util.Vector;

/**
 * This class implements C.A.R Hoare's Quick Sort algorithm.  It can be
 * used with Vectors, Object arrays, and arrays of elements that
 * implement OrderedData.  In the first two cases, an ordering
 * relationship must be provided.
 * @see OrderedData
 * @see Comparator
 * @author jjh
 * @version $Aliases: Thesis_Synch_1,Release_3.2,Release_3.3,Release_3.4,Release_3.4.1,Release_3.4.2,Release_3.4.3,Release_3.5_alpha_0,Release_3.5_alpha_1,Release_3.5_alpha_2,Release_3.5_beta_1,Release_3.9,Release_3.9.1,Release_3.9.2,Release_3.9.3,Release_3.9.4,Release_3.9.5,Release_3.9.6,Release_3.9.7,Release_3.9.8,Release_3.9.9,Release_3.9.10,Release_3.9.13,Release_3.9.14 $ $Revision: 1.6 $
 */
public class QuickSort
{
  private static void swap(Object a[], int i, int j)
  {
    Object t = a[i];
    a[i] = a[j];
    a[j] = t;
  }

  private static void swap(Vector vector, int i, int j)
  {
    Object temp = vector.elementAt(i);
    vector.setElementAt(vector.elementAt(j), i);
    vector.setElementAt(temp, j);
  }

  private static void quickSort(OrderedData a[], int lo0, int hi0)
  {
    int lo = lo0;
    int hi = hi0;
    OrderedData mid;
    if (hi0 > lo0)
      {
        /* Arbitrarily establishing partition element as the midpoint of
         * the array.
         */
        mid = a[(lo0 + hi0) / 2];

        // loop through the array until indices cross
        while (lo <= hi)
          {
            /* find the first element that is greater than or equal to
             * the partition element starting from the left Index.
             */
            while((lo < hi0) && (a[lo].isLess(mid))) ++lo;

            /* find an element that is smaller than or equal to
             * the partition element starting from the right Index.
             */
            while((hi > lo0) && (a[hi].isGreater(mid))) --hi;

            // if the indexes have not crossed, swap
            if (lo <= hi)
              {
                swap(a, lo, hi);
                ++lo;
                --hi;
              }
          }

        /* If the right index has not reached the left side of array
         * must now sort the left partition.
         */
        if (lo0 < hi) quickSort(a, lo0, hi);

        /* If the left index has not reached the right side of array
         * must now sort the right partition.
         */
        if (lo < hi0) quickSort(a, lo, hi0);
      }
  }

  /**
   * Sorts the specified array of OrderedData objects. These objects are
   * responsible for defining an appropriate relation order.
   * @param a The array to be sorted.
   */
  public static void sort(OrderedData a[])
  {
    quickSort(a, 0, a.length - 1);
  }

  private static void
  quickSort(Object a[], int lo0, int hi0, Comparator r)
  {
    int lo = lo0;
    int hi = hi0;
    Object mid;
    if (hi0 > lo0)
      {
        /* Arbitrarily establishing partition element as the midpoint of
         * the array.
         */
        mid = a[(lo0 + hi0) / 2];

        // loop through the array until indices cross
        while (lo <= hi)
          {
          /* find the first element that is greater than or equal to
           * the partition element starting from the left Index.
           */
          while((lo < hi0) && (r.isLess(a[lo], mid))) ++lo;

          /* find an element that is smaller than or equal to
           * the partition element starting from the right Index.
           */
          while((hi > lo0) && (r.isGreater(a[hi], mid))) --hi;

          // if the indexes have not crossed, swap
          if (lo <= hi) { swap(a, lo, hi); ++lo; --hi; }
        }

        /* If the right index has not reached the left side of array
         * must now sort the left partition.
         */
        if (lo0 < hi) quickSort(a, lo0, hi, r);

        /* If the left index has not reached the right side of array
         * must now sort the right partition.
         */
        if (lo < hi0) quickSort(a, lo, hi0, r);
      }
  }

  /**
   * Sorts the specified array of objects. The Comparator is
   * responsible for defining an appropriate relation order.
   * @param a The array to be sorted.
   * @param r The Comparator that defines an order.
   */
  public static void sort(Object a[], Comparator r)
  {
    quickSort(a, 0, a.length - 1, r);
  }

  private static void
  quickSort(Vector vector, int lo0, int hi0, Comparator r)
  {
    int lo = lo0;
    int hi = hi0;
    Object mid;
    if (hi0 > lo0)
      {
        /* Arbitrarily establishing partition element as the midpoint of
         * the array.
         */
        mid = vector.elementAt((lo0 + hi0) / 2);

        // loop through the array until indices cross
        while (lo <= hi)
          {
          /* find the first element that is greater than or equal to
           * the partition element starting from the left Index.
           */
          while((lo < hi0) && (r.isLess(vector.elementAt(lo), mid))) ++lo;

          /* find an element that is smaller than or equal to
           * the partition element starting from the right Index.
           */
          while((hi > lo0) && (r.isGreater(vector.elementAt(hi), mid))) --hi;

          // if the indexes have not crossed, swap
          if (lo <= hi) { swap(vector, lo, hi); ++lo; --hi; }
        }

        /* If the right index has not reached the left side of array
         * must now sort the left partition.
         */
        if (lo0 < hi) quickSort(vector, lo0, hi, r);

        /* If the left index has not reached the right side of array
         * must now sort the right partition.
         */
        if (lo < hi0) quickSort(vector, lo, hi0, r);
      }
  }

  /**
   * Sorts the specified array of objects. The Comparator is
   * responsible for defining an appropriate relation order.
   * @param vector The array to be sorted.
   * @param r The Comparator that defines an order.
   */
  public static void sort(Vector vector, Comparator r)
  {
    quickSort(vector, 0, vector.size() - 1, r);
  }
}
