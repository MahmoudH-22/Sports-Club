package sportsclub.util;

import java.util.Comparator;


public final class GenericSort {

    private GenericSort() {
    }

  
    public static <E extends Comparable<E>> void sort(E[] list) {
        if (list == null) {
            throw new IllegalArgumentException("List cannot be null");
        }
        for (int i = 0; i < list.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < list.length; j++) {
                if (list[j].compareTo(list[min]) < 0) {
                    min = j;
                }
            }
            swap(list, i, min);
        }
    }

  
    public static <E> void sort(E[] list, Comparator<? super E> c) {
        if (list == null || c == null) {
            throw new IllegalArgumentException("List and comparator cannot be null");
        }
        for (int i = 0; i < list.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < list.length; j++) {
                if (c.compare(list[j], list[min]) < 0) {
                    min = j;
                }
            }
            swap(list, i, min);
        }
    }

    private static <E> void swap(E[] list, int i, int j) {
        if (i != j) {
            E tmp = list[i];
            list[i] = list[j];
            list[j] = tmp;
        }
    }
}
