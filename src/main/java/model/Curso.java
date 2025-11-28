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
public class Curso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "carga_horaria", nullable = false)
    private Integer cargaHoraria;

    // REMOVIDO CascadeType.ALL - a exclusão em cascata deve ser feita manualmente no DAO.
    @OneToMany(mappedBy = "curso", fetch = FetchType.LAZY)
    private List<Disciplina> disciplinas = new ArrayList<>();

    public Curso(Long id, String nome, Integer cargaHoraria) {
        this.id = id;
        this.nome = nome;
        this.cargaHoraria = cargaHoraria;
    }

    @Override
    public String toString() {
        return nome;
    }

    // Método auxiliar para adicionar disciplina
    public void adicionarDisciplina(Disciplina disciplina) {
        if (disciplinas == null) {
            disciplinas = new ArrayList<>();
        }
        disciplinas.add(disciplina);
        disciplina.setCurso(this);
    }

    // Método auxiliar para remover disciplina
    public void removerDisciplina(Disciplina disciplina) {
        if (disciplinas != null) {
            disciplinas.remove(disciplina);
            disciplina.setCurso(null);
        }
    }
}