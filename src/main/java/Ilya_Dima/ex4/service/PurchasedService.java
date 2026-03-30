package Ilya_Dima.ex4.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Ilya_Dima.ex4.models.Song;
import Ilya_Dima.ex4.models.UserPurchase;
import Ilya_Dima.ex4.models.UserPurchaseRepository;

/**
 * Service to handle user purchased songs.
 */
@Service
public class PurchasedService {

    @Autowired
    private UserPurchaseRepository userPurchaseRepository;

    /**
     * Get all Purchased Songs by User id.
     * 
     * @param id id of the user.
     * @return List of songs owned by the user.
     */
    public List<Song> getAllPurchased(Long id) {
        List<UserPurchase> p = userPurchaseRepository.findByUserId(id);
        List<Song> result = new ArrayList<>();
        for (UserPurchase userPurchase : p) {
            result.add(userPurchase.getSong());
        }

        return result;
    }
}
