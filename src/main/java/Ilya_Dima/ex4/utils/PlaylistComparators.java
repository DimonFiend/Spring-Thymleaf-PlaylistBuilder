package Ilya_Dima.ex4.utils;

import java.util.Comparator;

import Ilya_Dima.ex4.models.PlaylistDto;

/**
 * Utility methods for building comparators over PlaylistDto.
 */
public class PlaylistComparators {
    /**
     * Return a Comparator for PlaylistDto based on the given sort key.
     * Supported keys:
     *   - "likes":    most liked first
     *   - "comments": most commented first
     *   - "alpha":    alphabetical by name A→Z
     *   - "recent":   newest first (nulls last)
     *   - default:     by ID (insertion order)
     *
     * @param sort the sort key
     * @return a Comparator<PlaylistDto>
     */
    public static Comparator<PlaylistDto> byKey(String sort) {
        if ("likes".equalsIgnoreCase(sort)) { //sort by top likes
            return Comparator.comparingInt(PlaylistDto::getLikes)
                    .reversed();
        }
        else if ("comments".equalsIgnoreCase(sort)) { //sort by most comments first
            return Comparator.comparingInt(PlaylistDto::getCommentsCount)
                    .reversed();
        }
        else if ("alpha".equalsIgnoreCase(sort)) { //Sorts by Alphabet
            return Comparator.comparing(PlaylistDto::getName, String.CASE_INSENSITIVE_ORDER);
        }
        else if ("recent".equalsIgnoreCase(sort)) { //Returns by Newest date with Nulls (in case) are last
            return Comparator.comparing(
                    PlaylistDto::getCreatedAt,
                    Comparator.nullsLast(Comparator.reverseOrder())
            );
        }

        //default no sort returns by ID
        return Comparator.comparing(PlaylistDto::getId);
    }
}

