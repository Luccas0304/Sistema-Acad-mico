package dao;

import model.Professor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.List;
import utils.JPAUtil;

public class ProfessorDAO implements GenericDAO<Professor> {

    public ProfessorDAO() {
        // Construtor vazio - EntityManager será criado para cada operação
    }

    @Override
    public void create(Professor professor) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.persist(professor);
            transaction.commit();
            System.out.println("✅ Professor criado: " + professor.getNome());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Erro ao criar professor: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void update(Professor professor) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.merge(professor);
            transaction.commit();
            System.out.println("✅ Professor atualizado: " + professor.getNome());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Erro ao atualizar professor: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void delete(Professor professor) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            // Busca o professor gerenciado
            Professor professorGerenciado = em.find(Professor.class, professor.getId());

            if (professorGerenciado != null) {
                // Remove associações com disciplinas
                professorGerenciado.getDisciplinas().clear();
                em.merge(professorGerenciado);

                // Remove turmas associadas
                removerTurmasAssociadas(em, professorGerenciado);

                // Agora pode excluir o professor
                em.remove(professorGerenciado);
                System.out.println("✅ Professor excluído: " + professor.getNome());
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            // Tratamento específico para erro de constraint
            String mensagemErro = e.getMessage();
            if (mensagemErro != null &&
                    (mensagemErro.toLowerCase().contains("constraint") ||
                            mensagemErro.toLowerCase().contains("foreign") ||
                            mensagemErro.toLowerCase().contains("integrity") ||
                            mensagemErro.toLowerCase().contains("chave estrangeira"))) {
                throw new RuntimeException(
                        "Não é possível excluir o professor '" + professor.getNome() + "' " +
                                "pois existem disciplinas ou turmas associadas a ele. " +
                                "Remova todas as associações primeiro."
                );
            }

            throw new RuntimeException("Erro ao excluir professor: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Remove turmas associadas a um professor
     */
    private void removerTurmasAssociadas(EntityManager em, Professor professor) {
        try {
            // Remove todas as turmas associadas a este professor
            int turmasRemovidas = em.createQuery("DELETE FROM Turma t WHERE t.professor = :professor")
                    .setParameter("professor", professor)
                    .executeUpdate();

            if (turmasRemovidas > 0) {
                System.out.println("✅ " + turmasRemovidas + " turmas removidas do professor: " + professor.getNome());
            }
        } catch (Exception e) {
            // Pode ignorar se não houver turmas
            System.out.println("ℹ️ Nenhuma turma associada ao professor: " + professor.getNome());
        }
    }

    @Override
    public Professor findById(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(Professor.class, id);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public List<Professor> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Professor> query = em.createQuery(
                    "SELECT p FROM Professor p ORDER BY p.nome", Professor.class);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public Professor findByEmail(String email) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Professor> query = em.createQuery(
                    "SELECT p FROM Professor p WHERE p.email = :email", Professor.class);
            query.setParameter("email", email);
            return query.getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Verifica se o professor pode ser excluído (não tem disciplinas ou turmas associadas)
     */
    public boolean podeExcluir(Professor professor) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Verifica disciplinas
            Long countDisciplinas = em.createQuery(
                            "SELECT COUNT(d) FROM Disciplina d WHERE :professor MEMBER OF d.professores", Long.class)
                    .setParameter("professor", professor)
                    .getSingleResult();

            // Verifica turmas.
            Long countTurmas = em.createQuery(
                            "SELECT COUNT(t) FROM Turma t WHERE t.professor.id = :professorId", Long.class)
                    .setParameter("professorId", professor.getId())
                    .getSingleResult();

            System.out.println("🔍 Professor " + professor.getNome() +
                    " - Disciplinas: " + countDisciplinas +
                    ", Turmas: " + countTurmas);

            return countDisciplinas == 0 && countTurmas == 0;
        } catch (Exception e) {
            System.err.println("❌ Erro ao verificar dependências do professor: " + e.getMessage());
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}