package com.umustudios.author;

import java.util.List;

/** Sums over all stories of one author. */
public record Totals(int stories, int publishedChapters, long views, long inLibraries) {

    static Totals of(List<StoryStat> stats) {
        return new Totals(stats.size(),
                stats.stream().mapToInt(StoryStat::publishedChapters).sum(),
                stats.stream().mapToLong(StoryStat::views).sum(),
                stats.stream().mapToLong(StoryStat::inLibraries).sum());
    }
}
