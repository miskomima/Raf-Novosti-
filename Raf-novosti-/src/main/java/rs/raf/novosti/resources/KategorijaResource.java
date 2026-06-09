package rs.raf.novosti.resources;

import rs.raf.novosti.entities.Kategorija;
import rs.raf.novosti.services.KategorijaService;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/kategorije")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class KategorijaResource {

    @Inject
    private KategorijaService kategorijaService;

    @GET
    public Response findAll() {
        return Response.ok(kategorijaService.findAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Integer id) {
        Kategorija kategorija = kategorijaService.findById(id);
        if (kategorija == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(kategorija).build();
    }

    @POST
    public Response save(Kategorija kategorija) {
        try {
            return Response.status(Response.Status.CREATED)
                    .entity(kategorijaService.save(kategorija)).build();
        } catch (RuntimeException e) {
            return Response.status(400).entity(e.getMessage()).build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Integer id, Kategorija kategorija) {
        kategorija.setId(id);
        return Response.ok(kategorijaService.update(kategorija)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Integer id) {
        try {
            kategorijaService.delete(id);
            return Response.noContent().build();
        } catch (RuntimeException e) {
            return Response.status(400).entity(e.getMessage()).build();
        }
    }
}
