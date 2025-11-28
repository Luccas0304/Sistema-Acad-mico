package model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Disciplina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    // Cascade MERGE e PERSIST apenas - não inclui REMOVE
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "disciplina_professor",
            joinColumns = @JoinColumn(name = "disciplina_id"),
            inverseJoinColumns = @JoinColumn(name = "professor_id")
    )
    private List<Professor> professores = new ArrayList<>();

    // Mapeamento das turmas da disciplina
    @OneToMany(mappedBy = "disciplina", fetch = FetchType.LAZY)
    private List<Turma> turmas = new ArrayList<>();

    public Disciplina(Long id, String nome, String descricao, Curso curso) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.curso = curso;
    }

    public String getNomesProfessores() {
        if (professores == null || professores.isEmpty()) {
            return "Nenhum professor";
        }
        StringBuilder nomes = new StringBuilder();
        for (Professor professor : professores) {
            if (nomes.length() > 0) {
                nomes.append(", ");
            }
            nomes.append(professor.getNome());
        }
        return nomes.toString();
    }

    // Métodos auxiliares para gerenciar professores.
    public void adicionarProfessor(Professor professor) {
        if (professores == null) {
            professores = new ArrayList<>();
        }
        if (!professores.contains(professor)) {
            professores.add(professor);
            if (!professor.getDisciplinas().contains(this)) {
                professor.getDisciplinas().add(this);
            }
        }
    }

    public void removerProfessor(Professor professor) {
        if (professores != null) {
            professores.remove(professor);
            if (professor.getDisciplinas().contains(this)) {
                professor.getDisciplinas().remove(this);
            }
        }
    }

    @Override
    public String toString() {
        return nome + (curso != null ? " - " + curso.getNome() : "");
    }
}