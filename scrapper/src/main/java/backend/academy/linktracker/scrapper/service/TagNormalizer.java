package backend.academy.linktracker.scrapper.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public final class TagNormalizer {

    private TagNormalizer() {}

    public static List<String> normalize(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        return new ArrayList<>(new LinkedHashSet<>(tags));
    }
}
