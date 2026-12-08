package com.jerotes.jerotes.entity.Interface;

import java.util.List;

public interface FactionEntity {

    default String getFirstFactionTypeName() {
        return "";
    }

    default List<String> getFactionTypeListEvenThoughTame() {
        return new java.util.ArrayList<>();
    }
}
