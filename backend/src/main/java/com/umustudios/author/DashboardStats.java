package com.umustudios.author;

import java.util.List;

public record DashboardStats(Totals totals, List<StoryStat> stories) {
}
