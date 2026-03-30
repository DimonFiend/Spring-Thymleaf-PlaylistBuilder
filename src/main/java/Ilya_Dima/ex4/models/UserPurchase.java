package Ilya_Dima.ex4.models;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a purchase record: which {@link User} bought which {@link Song},
 * and when. Enforces uniqueness so that each user can only purchase a given
 * song once.
 */
@Entity @Getter @Setter
@Table(name = "user_purchases", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "user_id", "song_id" })
})
public class UserPurchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "song_id")
    private Song song;

    private java.time.LocalDateTime purchasedAt = LocalDateTime.now();
}
