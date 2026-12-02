package com.handana.data.content;

import com.handana.annotations.Author;

/** One normal ending band from endings.json, e.g. BEST = 85 and up. */
@Author(name = "TBD", date = "2026-12-01")
public record EndingInfo(String id, int min, int max, String title, String summary) {}
