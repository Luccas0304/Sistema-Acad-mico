package dao;

import model.Curso;
import model.Disciplina;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.List;
import utils.JPAUtil;

public class CursoDAO implements GenericDAO<Curso> {

    public CursoDAO() {
        // Construtor vazio - EntityManager será criado para cada operação
    }

    @Override
    public void create(Curso curso) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.persist(curso);
            transaction.commit();
            System.out.println("✅ Curso criado: " + curso.getNome());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Erro ao criar curso: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void update(Curso curso) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.merge(curso);
            transaction.commit();
            System.out.println("✅ Curso atualizado: " + curso.getNome());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Erro ao atualizar curso: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void delete(Curso curso) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            // Busca o curso gerenciado no contexto atual
            Curso cursoGerenciado = em.find(Curso.class, curso.getId());

            if (cursoGerenciado != null) {
                // Remove todas as disciplinas associadas a este curso primeiro
                removerDisciplinasAssociadas(em, cursoGerenciado);

                // Agora pode excluir o curso
                em.remove(cursoGerenciado);
                System.out.println("✅ Curso excluído: " + curso.getNome());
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
                        "Não é possível excluir o curso '" + curso.getNome() + "' " +
                                "pois existem disciplinas ou outras entidades associadas a ele. " +
                                "Remova todas as associações primeiro."
                );
            }

            throw new RuntimeException("Erro ao excluir curso: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Remove todas as disciplinas associadas a um curso
     */
    private void removerDisciplinasAssociadas(EntityManager em, Curso curso) {
        try {
            // Busca todas as disciplinas associadas a este curso
            List<Disciplina> disciplinas = em.createQuery(
                            "SELECT d FROM Disciplina d WHERE d.curso = :curso", Disciplina.class)
                    .setParameter("curso", curso)
                    .getResultList();

            // Remove cada disciplina
            for (Disciplina disciplina : disciplinas) {
                // Primeiro remove as turmas associadas à disciplina (se houver)
                removerTurmasDaDisciplina(em, disciplina);

                // Remove a associação com professores
                disciplina.getProfessores().clear();
                em.merge(disciplina);

                // Agora remove a disciplina
                em.remove(disciplina);
                System.out.println("✅ Disciplina removida: " + disciplina.getNome());
            }

            // Força o flush para aplicar as remoções
            em.flush();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao remover disciplinas do curso: " + e.getMessage(), e);
        }
    }

    /**
     * Remove turmas associadas a uma disciplina
     */
    private void removerTurmasDaDisciplina(EntityManager em, Disciplina disciplina) {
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

    /**
     * Verifica se o curso pode ser excluído (não tem disciplinas associadas)
     * USA CONSULTA DIRETA NO BANCO PARA EVITAR LAZY LOADING
     */
    public boolean podeExcluir(Curso curso) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Consulta direta no banco - não depende do lazy loading
            Long countDisciplinas = em.createQuery(
                            "SELECT COUNT(d) FROM Disciplina d WHERE d.curso.id = :cursoId", Long.class)
                    .setParameter("cursoId", curso.getId())
                    .getSingleResult();

            System.out.println("🔍 Curso " + curso.getNome() + " tem " + countDisciplinas + " disciplinas associadas");
            return countDisciplinas == 0;
        } catch (Exception e) {
            System.err.println("❌ Erro ao verificar dependências do curso: " + e.getMessage());
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * .Conta disciplinas por curso - evita lazy loading
     */
    public int countDisciplinasPorCurso(Long cursoId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(d) FROM Disciplina d WHERE d.curso.id = :cursoId", Long.class)
                    .setParameter("cursoId", cursoId)
                    .getSingleResult();
            return count.intValue();
        } catch (Exception e) {
            System.err.println("Erro ao contar disciplinas: " + e.getMessage());
            return 0;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public Curso findById(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(Curso.class, id);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public List<Curso> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Curso> query = em.createQuery(
                    "SELECT c FROM Curso c ORDER BY c.nome", Curso.class);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Conta quantos cursos existem
     */
    public long count() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(c) FROM Curso c", Long.class);
            return query.getSingleResult();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}