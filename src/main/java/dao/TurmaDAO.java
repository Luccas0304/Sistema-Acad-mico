package dao;

import model.Turma;
import model.Disciplina; // ADICIONE ESTE IMPORT
import model.Professor;  // ADICIONE ESTE IMPORT
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import utils.JPAUtil;

import java.util.List;
import java.util.ArrayList;

public class TurmaDAO implements GenericDAO<Turma> {

    public TurmaDAO() {
        // Construtor vazio - EntityManager será criado para cada operação
    }

    @Override
    public void create(Turma turma) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            System.out.println("💾 SALVANDO TURMA NO BANCO:");
            System.out.println("   - Semestre: " + turma.getSemestre());
            System.out.println("   - ID antes do persist: " + turma.getId());

            // VERIFICAÇÃO DETALHADA DAS ENTIDADES RELACIONADAS
            if (turma.getDisciplina() != null) {
                System.out.println("   - Disciplina ID: " + turma.getDisciplina().getId());
                if (turma.getDisciplina().getId() != null) {
                    Disciplina disciplinaManaged = em.find(Disciplina.class, turma.getDisciplina().getId());
                    turma.setDisciplina(disciplinaManaged);
                    System.out.println("   ✅ Disciplina carregada: " + disciplinaManaged.getNome());
                }
            }

            if (turma.getProfessor() != null) {
                System.out.println("   - Professor ID: " + turma.getProfessor().getId());
                if (turma.getProfessor().getId() != null) {
                    Professor professorManaged = em.find(Professor.class, turma.getProfessor().getId());
                    turma.setProfessor(professorManaged);
                    System.out.println("   ✅ Professor carregado: " + professorManaged.getNome());
                }
            }

            em.persist(turma);
            System.out.println("   ✅ Turma persistida no contexto");

            // Força o flush para ver se há erros de constraint
            em.flush();
            System.out.println("   ✅ Flush realizado");

            // VERIFICA SE O ID FOI GERADO
            System.out.println("   📍 ID da turma após persist: " + turma.getId());

            transaction.commit();
            System.out.println("   ✅ Transação commitada");

            // VERIFICAÇÃO FINAL
            System.out.println("   🎯 ID final da turma: " + turma.getId());

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
                System.err.println("   ❌ Transação revertida");
            }
            System.err.println("❌ Erro ao criar turma: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erro ao criar turma: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void update(Turma turma) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            System.out.println("🔄 ATUALIZANDO TURMA:");
            System.out.println("   - ID: " + turma.getId());
            System.out.println("   - Semestre: " + turma.getSemestre());

            // Garante que as entidades relacionadas estão no contexto
            if (turma.getDisciplina() != null && turma.getDisciplina().getId() != null) {
                turma.setDisciplina(em.merge(turma.getDisciplina()));
            }

            if (turma.getProfessor() != null && turma.getProfessor().getId() != null) {
                turma.setProfessor(em.merge(turma.getProfessor()));
            }

            em.merge(turma);
            transaction.commit();

            System.out.println("✅ Turma atualizada: " + turma.getSemestre());

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("❌ Erro ao atualizar turma: " + e.getMessage());
            throw new RuntimeException("Erro ao atualizar turma: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public void delete(Turma turma) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            // Busca a turma gerenciada
            Turma turmaGerenciada = em.find(Turma.class, turma.getId());

            if (turmaGerenciada != null) {
                em.remove(turmaGerenciada);
                System.out.println("✅ Turma excluída: " + turma.getSemestre());
            } else {
                System.out.println("⚠️ Turma não encontrada para exclusão: " + turma.getId());
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("❌ Erro ao excluir turma: " + e.getMessage());
            throw new RuntimeException("Erro ao excluir turma: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public Turma findById(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(Turma.class, id);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    @Override
    public List<Turma> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            System.out.println("🔍 Buscando todas as turmas com JOIN FETCH COMPLETO...");

            // Query com TODOS os JOINS necessários para evitar LazyInitialization
            TypedQuery<Turma> query = em.createQuery(
                    "SELECT DISTINCT t FROM Turma t " +
                            "LEFT JOIN FETCH t.disciplina d " +
                            "LEFT JOIN FETCH d.curso " + // ADICIONADO: Carrega o curso da disciplina
                            "LEFT JOIN FETCH t.professor " +
                            "ORDER BY t.semestre, t.horario", Turma.class);

            List<Turma> resultado = query.getResultList();
            System.out.println("✅ Turmas carregadas: " + resultado.size());

            // Debug detalhado.
            for (Turma turma : resultado) {
                System.out.println("   📋 Turma: " + turma.getSemestre() +
                        " | Disciplina: " + (turma.getDisciplina() != null ? turma.getDisciplina().getNome() : "null") +
                        " | Professor: " + (turma.getProfessor() != null ? turma.getProfessor().getNome() : "null") +
                        " | Curso: " + (turma.getDisciplina() != null && turma.getDisciplina().getCurso() != null ?
                        turma.getDisciplina().getCurso().getNome() : "null"));
            }

            return resultado;
        } catch (Exception e) {
            System.err.println("❌ Erro crítico ao buscar turmas: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public boolean hasConflitoHorario(String horario, String semestre, Long professorId, Long turmaId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Long> query;

            if (turmaId != null) {
                query = em.createQuery(
                        "SELECT COUNT(t) FROM Turma t WHERE t.horario = :horario " +
                                "AND t.semestre = :semestre AND t.professor.id = :professorId " +
                                "AND t.id != :turmaId", Long.class);
                query.setParameter("turmaId", turmaId);
            } else {
                query = em.createQuery(
                        "SELECT COUNT(t) FROM Turma t WHERE t.horario = :horario " +
                                "AND t.semestre = :semestre AND t.professor.id = :professorId", Long.class);
            }

            query.setParameter("horario", horario);
            query.setParameter("semestre", semestre);
            query.setParameter("professorId", professorId);

            Long count = query.getSingleResult();
            boolean conflito = count > 0;

            if (conflito) {
                System.out.println("⚠️ Conflito de horário detectado para professor ID: " + professorId);
            }

            return conflito;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Método para verificar diretamente o que está no banco
     */
    public void verificarBancoDiretamente() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            System.out.println("=== VERIFICAÇÃO DIRETA DO BANCO ===");

            // Verifica turmas
            List<Object[]> turmas = em.createNativeQuery("SELECT * FROM turma").getResultList();
            System.out.println("📊 Turmas na tabela (SQL nativo): " + turmas.size());

            for (Object[] turma : turmas) {
                System.out.println("   - ID: " + turma[0] +
                        " | Semestre: " + turma[1] +
                        " | Horário: " + turma[2] +
                        " | Disciplina_ID: " + turma[3] +
                        " | Professor_ID: " + turma[4]);
            }

            // Verifica disciplinas
            List<Object[]> disciplinas = em.createNativeQuery("SELECT * FROM disciplina").getResultList();
            System.out.println("📚 Disciplinas na tabela: " + disciplinas.size());

            // Verifica professores
            List<Object[]> professores = em.createNativeQuery("SELECT * FROM professor").getResultList();
            System.out.println("👨‍🏫 Professores na tabela: " + professores.size());

        } catch (Exception e) {
            System.err.println("❌ Erro na verificação do banco: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Método para teste de conexão
     */
    public void testarConexaoTurmas() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            System.out.println("=== TESTE DE CONEXÃO TURMAS ===");

            // Testa count
            Long count = em.createQuery("SELECT COUNT(t) FROM Turma t", Long.class).getSingleResult();
            System.out.println("📊 Total de turmas no banco: " + count);

            // Testa busca sem JOIN FETCH primeiro
            List<Turma> turmasSimples = em.createQuery("SELECT t FROM Turma t", Turma.class).getResultList();
            System.out.println("🔍 Turmas encontradas (sem JOIN): " + turmasSimples.size());

            for (Turma turma : turmasSimples) {
                System.out.println("   - Turma ID: " + turma.getId() + " | Semestre: " + turma.getSemestre());
                try {
                    System.out.println("     Disciplina: " + (turma.getDisciplina() != null ? turma.getDisciplina().getNome() : "NULL (Lazy)"));
                } catch (Exception e) {
                    System.out.println("     Disciplina: ERRO LAZY LOADING");
                }
            }

            // Testa busca com JOIN FETCH
            List<Turma> turmasComJoin = em.createQuery(
                    "SELECT t FROM Turma t LEFT JOIN FETCH t.disciplina LEFT JOIN FETCH t.professor", Turma.class).getResultList();
            System.out.println("🔍 Turmas encontradas (com JOIN): " + turmasComJoin.size());

            for (Turma turma : turmasComJoin) {
                System.out.println("   - Turma: " + turma.getSemestre() +
                        " | Disciplina: " + (turma.getDisciplina() != null ? turma.getDisciplina().getNome() : "NULL") +
                        " | Professor: " + (turma.getProfessor() != null ? turma.getProfessor().getNome() : "NULL"));
            }

        } catch (Exception e) {
            System.err.println("❌ Erro no teste de turmas: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}