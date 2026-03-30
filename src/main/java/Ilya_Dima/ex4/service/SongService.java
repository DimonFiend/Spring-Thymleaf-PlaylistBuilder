package Ilya_Dima.ex4.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import Ilya_Dima.ex4.exceptions.AudioFileNotFoundException;
import Ilya_Dima.ex4.exceptions.SongAlreadyExistsException;
import Ilya_Dima.ex4.exceptions.SongNotFoundException;
import Ilya_Dima.ex4.exceptions.SongUploadFailedException;
import Ilya_Dima.ex4.models.CategoryRepository;
import Ilya_Dima.ex4.models.Song;
import Ilya_Dima.ex4.models.SongRepository;
import Ilya_Dima.ex4.models.UserPurchaseRepository;
import jakarta.transaction.Transactional;

/**
 * Service for managing Song entities: uploading, deleting, retrieving and
 * filtering songs, as well as serving audio data and toggling visibility
 * in the shop.
 */
@Service
public class SongService {
    @Autowired
    SongRepository songRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserPurchaseRepository userPurchaseRepository;

    /**
     * Add a new MP3/WAV file to the repository.
     *
     * @param file       multipart file to upload
     * @param category   the category name (must exist in CategoryRepository)
     * @param songName   display name for the song
     * @param AuthorName artist/author name
     * @throws SongAlreadyExistsException if a song with same name+author already exists
     * @throws SongUploadFailedException  if reading file bytes fails
     */
    public void addSong(MultipartFile file, String category, String songName, String AuthorName)
            throws SongUploadFailedException, SongAlreadyExistsException {
        if (songRepository.findBySongNameAndSongAuthor(songName, AuthorName) != null) {
            throw new SongAlreadyExistsException("Song Already Exists");
        }

        Song song = new Song();
        song.setFilename(file.getOriginalFilename());
        song.setSize(file.getSize());
        try {
            song.setData(file.getBytes());
        } catch (IOException e) {
            throw new SongUploadFailedException("Upload Failed");
        }
        song.setCategory(categoryRepository.findByName(category));
        song.setSongName(songName);
        song.setSongAuthor(AuthorName);

        songRepository.save(song);
    }

    /**
     * Delete a song and all user purchases referencing it.
     *
     * @param id song ID to delete
     */
    @Transactional
    public void deleteSong(long id) {
        userPurchaseRepository.deleteBySongId(id);
        songRepository.deleteById(id);
    }

    /**
     * Fetch all songs in the repository.
     *
     * @return list of all Song entities
     */
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    /**
     * Load the raw audio data for streaming/download.
     *
     * @param filename the stored filename
     * @return a ByteArrayResource wrapping the binary data
     * @throws AudioFileNotFoundException if no Song matches
     */
    public Resource loadAsResource(String filename) throws AudioFileNotFoundException {
        Song song = songRepository.findByFilename(filename);
        if (song == null) {
            throw new AudioFileNotFoundException("File not found: " + filename);
        }

        return new ByteArrayResource(song.getData());
    }

    /**
     * Get a Song entity by its database ID.
     *
     * @param id the song ID
     * @return the Song
     * @throws SongNotFoundException if no Song with that ID
     */
    public Song getById(Long id) throws SongNotFoundException {
        return songRepository.findById(id).orElseThrow(
                SongNotFoundException::new);
    }

    /**
     * Flip whether a song appears in the shop listing.
     *
     * @param id the song ID
     */
    public void toggleShow(long id) {
        Optional<Song> s = songRepository.findById(id);
        if (s.isEmpty())
            return;

        Song song = s.get();
        song.setShowInShop(!song.isShowInShop());
        songRepository.save(song);
    }

    /**
     * Filter the song list by category and/or author, populating the model
     * with the selected criteria for UI.
     *
     * @param category chosen category (or null/empty)
     * @param author   chosen author (or null/empty)
     * @param model    Spring MVC model (for selectedCategory/Author attributes)
     * @return list of matching Song entities
     */
    public List<Song> filterByCategoryAndAuthor(String category, String author, Model model) {
        if (category != null && !category.isEmpty() && author != null && !author.isEmpty()) {
            model.addAttribute("selectedCategory", category);
            model.addAttribute("selectedAuthor", author);
            return songRepository.findByCategoryNameAndSongAuthor(category, author);
        } else if (category != null && !category.isEmpty()) {
            model.addAttribute("selectedCategory", category);
            return songRepository.findByCategoryName(category);
        } else if (author != null && !author.isEmpty()) {
            model.addAttribute("selectedAuthor", author);
            return songRepository.findBySongAuthor(author);
        }
        return songRepository.findAll();
    }

    /**
     * Retrieve distinct sorted author names for filter dropdown.
     *
     * @return list of songAuthor strings
     */
    public List<String> getAuthors() {
        return songRepository.findDistinctSongAuthorsOrdered();
    }
}
