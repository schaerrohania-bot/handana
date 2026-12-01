package com.handana.data.content;

import com.handana.annotations.Author;
import java.util.Map;

@Author(name = "TBD", date = "2026-12-01")
public record StoryBeat(String prompt, Map<String, Integer> choicePoints) {}
