package com.example.bench;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Path("/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemResource {
    @PersistenceContext private EntityManager em;

    @GET @Transactional(readOnly = true)
    public List<Item> list(@QueryParam("categoryId") Long categoryId, @QueryParam("page") @DefaultValue("0") int page, @QueryParam("size") @DefaultValue("50") int size) {
        var q = categoryId == null
                ? em.createQuery("select i from Item i order by i.id", Item.class)
                : em.createQuery("select i from Item i where i.categoryId = :c order by i.id", Item.class).setParameter("c", categoryId);
        return q.setFirstResult(page * size).setMaxResults(size).getResultList(); }

    @GET @Path("/{id}") @Transactional(readOnly = true)
    public Response get(@PathParam("id") Long id) { Item i = em.find(Item.class, id); return i == null ? Response.status(404).build() : Response.ok(i).build(); }

    @POST @Transactional
    public Response create(Item i) { i.setId(null); em.persist(i); return Response.status(201).entity(i).build(); }

    @PUT @Path("/{id}") @Transactional
    public Response update(@PathParam("id") Long id, Item i) { if (em.find(Item.class, id) == null) return Response.status(404).build(); i.setId(id); return Response.ok(em.merge(i)).build(); }

    @DELETE @Path("/{id}") @Transactional
    public Response delete(@PathParam("id") Long id) { Item i = em.find(Item.class, id); if (i != null) em.remove(i); return Response.noContent().build(); }
}
