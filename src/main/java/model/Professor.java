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
public class Professor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 100)
    private String formacao;

    // Lado inverso do ManyToMany - SEM cascade
    @ManyToMany(mappedBy = "professores", fetch = FetchType.LAZY)
    private List<Disciplina> disciplinas = new ArrayList<>();

    // Mapeamento das turmas do professor
    @OneToMany(mappedBy = "professor", fetch = FetchType.LAZY)
    private List<Turma> turmas = new ArrayList<>();

    public Professor(Long id, String nome, String email, String formacao) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.formacao = formacao;
    }

    // Métodos auxiliares para gerenciar disciplinas
    public void adicionarDisciplina(Disciplina disciplina) {
        if (disciplinas == null) {
            disciplinas = new ArrayList<>();
        }
        if (!disciplinas.contains(disciplina)) {
            disciplinas.add(disciplina);
            if (!disciplina.getProfessores().contains(this)) {
                disciplina.getProfessores().add(this);
            }
        }
    }

    public void removerDisciplina(Disciplina disciplina) {
        if (disciplinas != null) {
            disciplinas.remove(disciplina);
            if (disciplina.getProfessores().contains(this)) {
                disciplina.getProfessores().remove(this);
            }
        }
    }

    public void limparDisciplinas() {
        if (disciplinas != null) {
            // Remove este professor de todas as disciplinas.
            for (Disciplina disciplina : new ArrayList<>(disciplinas)) {
                disciplina.getProfessores().remove(this);
            }
            disciplinas.clear();
        }
    }

    @Override
    public String toString() {
        return nome + (formacao != null ? " - " + formacao : "");
    }
}