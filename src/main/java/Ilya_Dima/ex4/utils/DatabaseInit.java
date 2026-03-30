package Ilya_Dima.ex4.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import Ilya_Dima.ex4.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;

/**
 * Helper class to init the DB before run.
 * Use if the db resets on every run or if running first time.
 * otherwise comment out.
 */
@Component
public class DatabaseInit implements CommandLineRunner {
    private record SongMeta(String filename, String category, String title, String author) {}

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SongRepository songRepository;

    @Override

    public void run(String... args){
        initCategories();
        initRoles();
        initAdmin();
        initSongs();
    }

    /**
     * Inits the categories table with some arbitrary categories.
     */
    private void initCategories() {
        List<String> defaultCategories = List.of("Rock", "Metal", "Electronic", "Classic");

        for (String catName : defaultCategories) {
            if (!categoryRepository.existsByName(catName)) {
                Category category = new Category();
                category.setName(catName);
                categoryRepository.save(category);
            }
        }
    }

    /**
     * Inits all available user roles in the db.
     */
    private void initRoles() {
        List<String> defaultRoles = List.of("ROLE_ADMIN", "ROLE_MODERATOR", "ROLE_USER");

        for (String roleName : defaultRoles) {
            if (!userRoleRepository.existsByRole(roleName)) {
                UserRole userRole = new UserRole();
                userRole.setRole(roleName);
                userRoleRepository.save(userRole);
            }
        }
    }

    private void initSongs()
    {
        List<SongMeta> songs = List.of(new SongMeta("DJ Tiesto - Adagio For Strings.mp3", "Electro", "Dj Tiesto", "Adagio For Strings"),
                new SongMeta("Illenium - Fractures Trivecta Remix.mp3", "Electro", "Fractures Trivecta Remix", "Illenium"),
                new SongMeta("Megadeth - Symphony Of Destruction.mp3", "Metal", "Symphony of Destruction", "Megadeth"),
                new SongMeta("Metallica - One.mp3", "Metal", "One", "Metallica"),
                new SongMeta("Nirvana - Heart-Shaped Box.mp3", "Grunge", "Heart Shaped Box", "Nirvana"),
                new SongMeta("Red Hot Chili Peppers - Californication.mp3", "Rock", "Californication", "Red Hot Chili Peppers"),
                new SongMeta("Би-2  Полковнику никто не пишет.mp3", "Rock", "Полковнику никто не пишет", "Би-2"));

        initSongsDB(songs);
    }

    private void initSongsDB(List<SongMeta> songs) {
        for (SongMeta m : songs)
        {
            if (songRepository.findBySongNameAndSongAuthor(m.title(), m.author()) != null)
                continue;

            String catName = m.category();
            // ensure category
            Category cat = Optional.ofNullable(categoryRepository.findByName(catName))
                    .orElseGet(() -> {
                        Category c = new Category();
                        c.setName(catName);
                        return categoryRepository.save(c);
                    });

            // load the file from classpath:/audio/…
            Resource res = new ClassPathResource("audio/" + m.filename());
            if (!res.exists()) {
                System.err.println("Missing: " + m.filename());
                continue;
            }

            try (InputStream in = res.getInputStream()) {
                byte[] data = StreamUtils.copyToByteArray(in);

                // build & save Song entity directly
                Song song = new Song();
                song.setFilename(m.filename());
                song.setSize(data.length);
                song.setData(data);
                song.setCategory(cat);
                song.setSongName(m.title());
                song.setSongAuthor(m.author());
                songRepository.save(song);
            } catch (IOException e) {
                System.err.println("ERROR loading " + m.filename() + ": " + e.getMessage());
            }
        }
    }


    /**
     * Inits an admin user.
     */
    private void initAdmin() {
        if (userRepository.existsByMail("admin@admin"))
            return;
        var bCryptPasswordEncoder = new BCryptPasswordEncoder();
        User user = new User();
        user.setMail("admin@admin");
        user.setName("adam");
        user.setPassword(bCryptPasswordEncoder.encode("admin"));
        user.setRole("ROLE_ADMIN");

        userRepository.save(user);
    }
}
