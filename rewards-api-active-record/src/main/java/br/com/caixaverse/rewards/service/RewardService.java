package br.com.caixaverse.rewards.service;

import br.com.caixaverse.rewards.dto.CreateRewardRequest;
import br.com.caixaverse.rewards.dto.RewardResponse;
import br.com.caixaverse.rewards.model.Reward;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RewardService {
    @Transactional
    public RewardResponse create(CreateRewardRequest request) {
        Reward reward = new Reward();
        reward.name = request.name().strip();
        reward.points = request.points();
        reward.persistAndFlush();
        return toResponse(reward);
    }

    @Transactional
    public Optional<RewardResponse> findById(Long id) {
        return Reward.<Reward>findByIdOptional(id).map(this::toResponse);
    }

    @Transactional
    public List<RewardResponse> search(String name) {
        // Sem filtro (ou filtro em branco): lista o catálogo inteiro.
        List<Reward> rewards = name == null || name.isBlank()
                ? Reward.listOrdered()
                : Reward.searchByName(name.strip());
        return rewards.stream().map(this::toResponse).toList();
    }

    private RewardResponse toResponse(Reward reward) {
        return new RewardResponse(reward.id, reward.name, reward.points);
    }
}
