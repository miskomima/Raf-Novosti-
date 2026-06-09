 package rs.raf.novosti.resources;

import rs.raf.novosti.services.ReakcijaService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;

@Path("/reakcije")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReakcijaResource {

    @Inject
    private ReakcijaService reakcijaService;

    @POST
    @Path("/vest/{id}")
    public Response reactVest(
            @PathParam("id") Integer id,
            @QueryParam("tip") String tip,
            @QueryParam("sessionId") String sessionId) {
        reakcijaService.react(id, sessionId, tip, "vest");
        return Response.ok().build();
    }

    @POST
    @Path("/komentar/{id}")
    public Response reactKomentar(
            @PathParam("id") Integer id,
            @QueryParam("tip") String tip,
            @QueryParam("sessionId") String sessionId) {
        reakcijaService.react(id, sessionId, tip, "komentar");
        return Response.ok().build();
    }

    @GET
    @Path("/vest/{id}/count")
    public Response countVest(@PathParam("id") Integer id) {
        return Response.ok(reakcijaService.getCounts(id, "vest")).build();
    }

    @GET
    @Path("/komentar/{id}/count")
    public Response countKomentar(@PathParam("id") Integer id) {
        return Response.ok(reakcijaService.getCounts(id, "komentar")).build();
    }

    @GET
    @Path("/vest/{id}/user")
    public Response getUserReakcijaVest(
            @PathParam("id") Integer id,
            @QueryParam("sessionId") String sessionId) {
        String tip = reakcijaService.getUserReakcija(id, sessionId, "vest");
        return Response.ok(Map.of("tip", tip != null ? tip : "")).build();
    }

    @GET
    @Path("/komentar/{id}/user")
    public Response getUserReakcijaKomentar(
            @PathParam("id") Integer id,
            @QueryParam("sessionId") String sessionId) {
        String tip = reakcijaService.getUserReakcija(id, sessionId, "komentar");
        return Response.ok(Map.of("tip", tip != null ? tip : "")).build();
    }
}