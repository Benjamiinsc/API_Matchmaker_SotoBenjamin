package DAO;

import dtos.ProfileDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author benja
 */
public class PerfilDAO {

    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("MatchmakerPU");

    public void agregar(ProfileDTO perfilDTO) {
        EntityManager em = emf.createEntityManager();
        try {
            Profile perfil = mapToEntity(perfilDTO);
            em.getTransaction().begin();
            em.persist(perfil);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public List<ProfileDTO> buscarPorCriterios(int edad, String pais, String genero) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT p FROM Profile p WHERE p.edad = :edad AND p.pais = :pais AND p.genero = :genero";
            TypedQuery<Profile> query = em.createQuery(jpql, Profile.class);
            query.setParameter("edad", edad);
            query.setParameter("pais", pais);
            query.setParameter("genero", genero);
            List<Profile> listaEntidades = query.getResultList();
            return listaEntidades.stream()
                    .map(entidad -> mapToDTO(entidad))
                    .collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

    private ProfileDTO mapToDTO(Profile p) {
        return new ProfileDTO(
                p.getNombre(),
                p.getApellidoPaterno(),
                p.getApellidoMaterno(),
                p.getFechaNacimiento(),
                p.getFoto(),
                p.getCorreoElectronico(),
                p.getGenero(),
                p.getPais(),
                p.getTelefono(),
                p.getCelular(),
                p.getDireccion(),
                p.getEdad()
        );
    }

    private Profile mapToEntity(ProfileDTO dto) {
        if (dto == null) {
            return null;
        }
        Profile perfil = new Profile();
        perfil.setNombre(dto.getNombre());
        perfil.setApellidoPaterno(dto.getApellidoPaterno());
        perfil.setApellidoMaterno(dto.getApellidoMaterno());
        perfil.setFechaNacimiento(dto.getFechaNacimiento());
        perfil.setFoto(dto.getFoto());
        perfil.setCorreoElectronico(dto.getCorreoElectronico());
        perfil.setGenero(dto.getGenero());
        perfil.setPais(dto.getPais());
        perfil.setTelefono(dto.getTelefono());
        perfil.setCelular(dto.getCelular());
        perfil.setDireccion(dto.getDireccion());
        perfil.setEdad(dto.getEdad());
        return perfil;
    }

    public void cerrarFactory() {
        if (emf != null) {
            emf.close();
        }
    }
}
