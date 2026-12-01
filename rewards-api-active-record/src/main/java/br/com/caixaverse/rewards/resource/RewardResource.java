package br.com.caixaverse.rewards.resource;

import br.com.caixaverse.rewards.dto.CreateRewardRequest;
import br.com.caixaverse.rewards.dto.RewardResponse;
import br.com.caixaverse.rewards.service.RewardService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@Path("/rewards")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RewardResource {
    private final RewardService service;

    public RewardResource(RewardService service) {
        this.service = service;
    }

    @POST
    public Response create(@Valid @NotNull CreateRewardRequest request,
                           @Context UriInfo uriInfo) {
        RewardResponse created = service.create(request);
        var location = uriInfo.getAbsolutePathBuilder()
                .path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        return service.findById(id)
                .map(reward -> Response.ok(reward).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    // Solução da atividade do slide 74: coleção vazia retorna 200 [].
    @GET
    public List<RewardResponse> search(@QueryParam("name") String name) {
        return service.search(name);
    }
}
