package Ilya_Dima.ex4.utils;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import Ilya_Dima.ex4.models.Song;

/**
 * ShoppingCart class to hold user shoppingCart while the session is active.
 */
@Component
@SessionScope
public class ShoppingCart {
    private final List<Song> items = new ArrayList<>();

    /**
     * adds a song to the cart.
     * 
     * @param song song to add.
     */
    public void addItem(Song song) {
        if (!items.stream().anyMatch(i -> i.getId().equals(song.getId()))) {
            items.add(song);
        }
    }

    /**
     * remove a song from the cart.
     * 
     * @param id id of the song to remove.
     */
    public void removeItem(long id) {
        items.removeIf(i -> i.getId().equals(id));
    }

    /**
     * @return all items in the cart/
     */
    public List<Song> getItems() {
        return items;
    }

    /**
     * Clears the cart.
     */
    public void clear() {
        items.clear();
    }

    /**
     * @return number of items in the cart.
     */
    public int numOfItems() {
        return items.size();
    }
}
