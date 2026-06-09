package rs.raf.novosti.resources;

import rs.raf.novosti.entities.Vest;
import rs.raf.novosti.requests.VestRequest;
import rs.raf.novosti.services.VestService;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;

@Path("/vesti")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VestResource {

    @Inject
    private VestService vestService;

    @GET
    public Response findAll(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        return Response.ok(vestService.findAll(page, size)).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Integer id) {
        Vest vest = vestService.findById(id);
        if (vest == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(vest).build();
    }

    @GET
    @Path("/search")
    public Response search(
            @QueryParam("q") String q,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        return Response.ok(vestService.search(q, page, size)).build();
    }

    @GET
    @Path("/top")
    public Response findTopByPosete() {
        return Response.ok(vestService.findTopByPosete(10, 30)).build();
    }
    @GET
    @Path("/top-reakcije")
    public Response findTopByReakcije() {
        return Response.ok(
                vestService.findTopByReakcije(3)
        ).build();
    }

    @GET
    @Path("/tag/{naziv}")
    public Response findVestiByTag(
            @PathParam("naziv") String naziv,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        return Response.ok(vestService.findVestiByTag(naziv, page, size)).build();
    }

    @POST
    public Response save(VestRequest req) {
        Vest vest = toVest(req);
        return Response.status(Response.Status.CREATED)
                .entity(vestService.save(vest, req.getTagovi()))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Integer id, VestRequest req) {
        Vest vest = toVest(req);
        vest.setId(id);
        return Response.ok(vestService.update(vest, req.getTagovi())).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Integer id) {
        vestService.delete(id);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/poseta")
    public Response registerPoseta(@PathParam("id") Integer id, @QueryParam("sessionId") String sessionId) {
        vestService.registerPoseta(id, sessionId);
        return Response.noContent().build();
    }

    private Vest toVest(VestRequest req) {
        Vest v = new Vest();
        v.setNaslov(req.getNaslov());
        v.setTekst(req.getTekst());
        v.setDatumObjave(req.getDatumObjave() != null ? req.getDatumObjave() : LocalDateTime.now());
        v.setBrojPoseta(0);
        v.setKategorijaId(req.getKategorijaId());
        v.setAutorId(req.getAutorId());
        return v;
    }
}
