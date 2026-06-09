package rs.raf.novosti.resources;

import rs.raf.novosti.entities.Komentar;
import rs.raf.novosti.services.KomentarService;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/komentari")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class KomentarResource {

    @Inject
    private KomentarService komentarService;

    @GET
    @Path("/vest/{vestId}")
    public Response findByVestId(@PathParam("vestId") Integer vestId) {
        return Response.ok(komentarService.findByVestId(vestId)).build();
    }

    @POST
    public Response save(Komentar komentar) {
        return Response.status(Response.Status.CREATED)
                .entity(komentarService.save(komentar))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Integer id) {
        komentarService.delete(id);
        return Response.noContent().build();
    }
}
