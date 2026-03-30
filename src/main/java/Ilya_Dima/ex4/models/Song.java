package Ilya_Dima.ex4.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents an uploaded audio track in the system.
 * <p>
 * Stores metadata (title, author, file name, size, visibility) as well as
 * the binary audio data itself and its category association.
 * </p>
 */
@Entity
@Getter
@Setter
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String songName;
    private String songAuthor;
    private String filename;
    private long size;
    private boolean showInShop = true;

    @Lob
    @Column(name = "data", columnDefinition = "LONGBLOB")
    private byte[] data;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;
}
