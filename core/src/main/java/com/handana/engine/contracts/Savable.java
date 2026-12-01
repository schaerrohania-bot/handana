package com.handana.engine.contracts;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public interface Savable {
    String toJson();
    void fromJson(String json);
}
