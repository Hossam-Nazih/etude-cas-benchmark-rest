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
@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {
    @PersistenceContext private EntityManager em;

    @GET @Transactional(readOnly = true)
    public List<Category> list(@QueryParam("page") @DefaultValue("0") int page, @QueryParam("size") @DefaultValue("50") int size) {
        return em.createQuery("select c from Category c order by c.id", Category.class).setFirstResult(page * size).setMaxResults(size).getResultList(); }

    @GET @Path("/{id}") @Transactional(readOnly = true)
    public Response get(@PathParam("id") Long id) { Category c = em.find(Category.class, id); return c == null ? Response.status(404).build() : Response.ok(c).build(); }

    @GET @Path("/{id}/items") @Transactional(readOnly = true)
    public List<Item> items(@PathParam("id") Long id, @QueryParam("page") @DefaultValue("0") int page, @QueryParam("size") @DefaultValue("50") int size) {
        return em.createQuery("select i from Item i where i.categoryId = :c order by i.id", Item.class).setParameter("c", id).setFirstResult(page * size).setMaxResults(size).getResultList(); }

    @POST @Transactional
    public Response create(Category c) { c.setId(null); em.persist(c); return Response.status(201).entity(c).build(); }

    @PUT @Path("/{id}") @Transactional
    public Response update(@PathParam("id") Long id, Category c) { if (em.find(Category.class, id) == null) return Response.status(404).build(); c.setId(id); return Response.ok(em.merge(c)).build(); }

    @DELETE @Path("/{id}") @Transactional
    public Response delete(@PathParam("id") Long id) { Category c = em.find(Category.class, id); if (c != null) em.remove(c); return Response.noContent().build(); }
}
