package br.com.caixaverse.rewards.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "rewards")
public class Reward extends PanacheEntity {
    @Column(nullable = false, length = 255)
    public String name;

    @Column(nullable = false)
    public int points;

    public static Optional<Reward> findByName(String name) {
        return Reward.<Reward>find("name", name).firstResultOptional();
    }

    public static List<Reward> searchByName(String name) {
        return Reward.<Reward>list("locate(lower(?1), lower(name)) > 0 order by id", name);
    }

    public static List<Reward> listOrdered() {
        return Reward.<Reward>listAll(Sort.by("id"));
    }
}
