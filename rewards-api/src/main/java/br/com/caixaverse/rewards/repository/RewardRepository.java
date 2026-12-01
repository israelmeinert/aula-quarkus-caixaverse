package br.com.caixaverse.rewards.repository;

import br.com.caixaverse.rewards.model.Reward;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RewardRepository implements PanacheRepository<Reward> {
    public Optional<Reward> findByName(String name) {
        return find("name", name).firstResultOptional();
    }

    // Solução da atividade: busca parcial, sem distinguir maiúsculas.
    // LOCATE trata % e _ como caracteres literais; ?1 é um parâmetro HQL.
    public List<Reward> searchByName(String name) {
        return list("locate(lower(?1), lower(name)) > 0 order by id", name);
    }

    public List<Reward> listOrdered() {
        return listAll(Sort.by("id"));
    }
}
