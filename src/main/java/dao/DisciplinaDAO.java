package dao;

import model.Disciplina;
import model.Turma;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.List;
import utils.JPAUtil;

public class DisciplinaDAO implements GenericDAO<Disciplina> {

    public DisciplinaDAO() {
        // Construtor vazio - EntityManager será criado para cada operação
    }

    @Override
    public void create(Disciplina disciplina) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.persist(disciplina);
            transaction.commit();
            System.out.println("✅ Disciplina criada: " + disciplina.getNome());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Erro ao criar disciplina: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void update(Disciplina disciplina) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.merge(disciplina);
            transaction.commit();
            System.out.println("✅ Disciplina atualizada: " + disciplina.getNome());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Erro ao atualizar disciplina: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void delete(Disciplina disciplina) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            // Busca a disciplina gerenciada
            Disciplina disciplinaGerenciada = em.find(Disciplina.class, disciplina.getId());

            if (disciplinaGerenciada != null) {
                // Remove todas as turmas associadas primeiro
                removerTurmasAssociadas(em, disciplinaGerenciada);

                // Remove a disciplina
                em.remove(disciplinaGerenciada);
                System.out.println("✅ Disciplina excluída: " + disciplina.getNome());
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
                        "Não é possível excluir a disciplina '" + disciplina.getNome() + "' " +
                                "pois existem turmas associadas a ela. Remova as turmas primeiro."
                );
            }

            throw new RuntimeException("Erro ao excluir disciplina: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Remove turmas associadas a uma disciplina
     */
    private void removerTurmasAssociadas(EntityManager em, Disciplina disciplina) {
        try {
            // Remove todas as turmas associadas a esta disciplina
            int turmasRemovidas = em.createQuery("DELETE FROM Turma t WHERE t.disciplina = :disciplina")
                    .setParameter("disciplina", disciplina)
                    .executeUpdate();

            if (turmasRemovidas > 0) {
                System.out.println("✅ " + turmasRemovidas + " turmas removidas da disciplina: " + disciplina.getNome());
            }
        } catch (Exception e) {
            // Pode ignorar se não houver turmas
            System.out.println("ℹ️ Nenhuma turma associada à disciplina: " + disciplina.getNome());
        }
    }

    @Override
    public Disciplina findById(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(Disciplina.class, id);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public List<Disciplina> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // CARREGA O CURSO JUNTO (FETCH JOIN) PARA EVITAR LAZY LOADING
            TypedQuery<Disciplina> query = em.createQuery(
                    "SELECT d FROM Disciplina d LEFT JOIN FETCH d.curso ORDER BY d.nome", Disciplina.class);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    /**
     * Método para debug - busca disciplina com curso carregado
     */
    public Disciplina findByIdWithCurso(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Disciplina> query = em.createQuery(
                    "SELECT d FROM Disciplina d LEFT JOIN FETCH d.curso WHERE d.id = :id", Disciplina.class);
            query.setParameter("id", id);
            return query.getSingleResult();
        } catch (Exception e) {
            System.err.println("❌ Erro ao buscar disciplina com curso: " + e.getMessage());
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    public List<Disciplina> findByCurso(Long cursoId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Disciplina> query = em.createQuery(
                    "SELECT d FROM Disciplina d LEFT JOIN FETCH d.curso WHERE d.curso.id = :cursoId ORDER BY d.nome", Disciplina.class);
            query.setParameter("cursoId", cursoId);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * .Verifica se a disciplina pode ser excluída (não tem turmas associadas)
     */
    public boolean podeExcluir(Disciplina disciplina) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(t) FROM Turma t WHERE t.disciplina.id = :disciplinaId", Long.class)
                    .setParameter("disciplinaId", disciplina.getId())
                    .getSingleResult();

            System.out.println("🔍 Disciplina " + disciplina.getNome() + " tem " + count + " turmas associadas");
            return count == 0;
        } catch (Exception e) {
            System.err.println("❌ Erro ao verificar dependências da disciplina: " + e.getMessage());
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}