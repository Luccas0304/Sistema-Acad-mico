package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import dao.*;
import model.Curso;
import model.Disciplina;
import model.Professor;
import model.Turma;
import utils.AlertaUtil;

import java.io.IOException;

public class MainController {

    @FXML private StackPane contentPane;
    @FXML private Label lblTotalCursos;
    @FXML private Label lblTotalProfessores;
    @FXML private Label lblTotalDisciplinas;
    @FXML private Label lblTotalTurmas;

    private CursoDAO cursoDAO;
    private ProfessorDAO professorDAO;
    private DisciplinaDAO disciplinaDAO;
    private TurmaDAO turmaDAO;

    public void initialize() {
        try {
            // Inicializa os DAOs
            cursoDAO = new CursoDAO();
            professorDAO = new ProfessorDAO();
            disciplinaDAO = new DisciplinaDAO();
            turmaDAO = new TurmaDAO();

            // VERIFICA SE EXISTEM DADOS - SE NÃO, CRIA DADOS DE TESTE
            verificarECriarDadosTeste();

            // Atualiza as estatísticas
            atualizarEstatisticas();

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro de Inicialização",
                    "Erro ao inicializar o sistema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void verificarECriarDadosTeste() {
        // MUDANÇA AQUI: Sempre retorna sem criar dados
        // Isso impede a criação automática de cursos e professores
        System.out.println("ℹ️  Criação automática de dados de teste DESATIVADA");
        return;

    /* CÓDIGO COMENTADO - NÃO SERÁ EXECUTADO
    try {
        // Verifica se existem cursos
        if (cursoDAO.findAll().isEmpty()) {
            System.out.println("Criando dados de teste...");

            // Cria cursos de teste
            Curso curso1 = new Curso(null, "Engenharia de Software", 3600);
            Curso curso2 = new Curso(null, "Ciência da Computação", 3200);
            cursoDAO.create(curso1);
            cursoDAO.create(curso2);

            // Cria professores de teste
            Professor prof1 = new Professor(null, "Dr. Daniel Silva", "daniel@universidade.com", "Doutorado em Computação");
            Professor prof2 = new Professor(null, "Dra. Maria Santos", "maria@universidade.com", "Mestrado em Engenharia");
            professorDAO.create(prof1);
            professorDAO.create(prof2);

            .System.out.println("Dados de teste criados com sucesso!");
        }
    } catch (Exception e) {
        System.err.println("Erro ao criar dados de teste: " + e.getMessage());
    }
    */
    }

    private void atualizarEstatisticas() {
        try {
            lblTotalCursos.setText(String.valueOf(cursoDAO.findAll().size()));
            lblTotalProfessores.setText(String.valueOf(professorDAO.findAll().size()));
            lblTotalDisciplinas.setText(String.valueOf(disciplinaDAO.findAll().size()));
            lblTotalTurmas.setText(String.valueOf(turmaDAO.findAll().size()));
        } catch (Exception e) {
            System.err.println("Erro ao atualizar estatísticas: " + e.getMessage());
        }
    }

    private void carregarTela(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + fxmlFile));
            Parent tela = loader.load();

            // Atualiza o conteúdo principal
            contentPane.getChildren().clear();
            contentPane.getChildren().add(tela);

            // Atualiza o título da janela
            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.setTitle("Sistema Acadêmico - " + title);

            // Atualiza estatísticas após carregar uma tela
            atualizarEstatisticas();

        } catch (IOException e) {
            AlertaUtil.mostrarErro("Erro de Navegação",
                    "Erro ao carregar a tela: " + e.getMessage());
        }
    }

    @FXML
    private void abrirCadastroCursos() {
        carregarTela("CursoView.fxml", "Cadastro de Cursos");
    }

    @FXML
    private void abrirCadastroProfessores() {
        carregarTela("ProfessorView.fxml", "Cadastro de Professores");
    }

    @FXML
    private void abrirCadastroDisciplinas() {
        carregarTela("DisciplinaView.fxml", "Cadastro de Disciplinas");
    }

    @FXML
    private void abrirCadastroTurmas() {
        carregarTela("TurmaView.fxml", "Cadastro de Turmas");
    }

    // MÉTODOS PARA RELATÓRIOS
    @FXML
    private void listarTodosCursos() {
        try {
            StringBuilder relatorio = new StringBuilder();
            relatorio.append("=== RELATÓRIO DE CURSOS ===\n\n");

            var cursos = cursoDAO.findAll();
            if (cursos.isEmpty()) {
                relatorio.append("Nenhum curso cadastrado.\n");
            } else {
                for (var curso : cursos) {
                    // USA O DAO PARA CONTAR DISCIPLINAS - EVITA LAZY LOADING
                    int countDisciplinas = cursoDAO.countDisciplinasPorCurso(curso.getId());

                    relatorio.append("ID: ").append(curso.getId()).append("\n");
                    relatorio.append("Nome: ").append(curso.getNome()).append("\n");
                    relatorio.append("Carga Horária: ").append(curso.getCargaHoraria()).append(" horas\n");
                    relatorio.append("Disciplinas: ").append(countDisciplinas).append("\n");
                    relatorio.append("------------------------\n");
                }
            }

            mostrarRelatorio("Relatório de Cursos", relatorio.toString());

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Gerar Relatório",
                    "Erro ao gerar relatório de cursos: " + e.getMessage());
        }
    }

    @FXML
    private void listarTodasDisciplinas() {
        try {
            StringBuilder relatorio = new StringBuilder();
            relatorio.append("=== RELATÓRIO DE DISCIPLINAS ===\n\n");

            var disciplinas = disciplinaDAO.findAll();
            if (disciplinas.isEmpty()) {
                relatorio.append("Nenhuma disciplina cadastrada.\n");
            } else {
                for (var disciplina : disciplinas) {
                    relatorio.append("ID: ").append(disciplina.getId()).append("\n");
                    relatorio.append("Nome: ").append(disciplina.getNome()).append("\n");
                    relatorio.append("Descrição: ").append(disciplina.getDescricao()).append("\n");
                    relatorio.append("Curso: ").append(disciplina.getCurso() != null ? disciplina.getCurso().getNome() : "Nenhum").append("\n");
                    relatorio.append("Professores: ").append(disciplina.getProfessores() != null ? disciplina.getProfessores().size() : 0).append("\n");
                    relatorio.append("------------------------\n");
                }
            }

            mostrarRelatorio("Relatório de Disciplinas", relatorio.toString());

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Gerar Relatório",
                    "Erro ao gerar relatório de disciplinas: " + e.getMessage());
        }
    }
    @FXML
    private void limparTodosDados() {
        try {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Limpar Todos os Dados");
            confirmacao.setHeaderText("Esta ação é IRREVERSÍVEL!");
            confirmacao.setContentText("Todos os cursos, professores, disciplinas e turmas serão excluídos.\n\nDeseja continuar?");

            confirmacao.showAndWait().ifPresent(resposta -> {
                if (resposta == ButtonType.OK) {
                    try {
                        System.out.println("=== INICIANDO LIMPEZA DE DADOS ===");

                        // Limpa na ordem correta para respeitar constraints
                        System.out.println("Limpando turmas...");
                        turmaDAO.findAll().forEach(turma -> {
                            System.out.println("Removendo turma: " + turma.getDisciplina().getNome() + " - " + turma.getSemestre());
                            turmaDAO.delete(turma);
                        });

                        System.out.println("Limpando disciplinas...");
                        disciplinaDAO.findAll().forEach(disciplina -> {
                            System.out.println("Removendo disciplina: " + disciplina.getNome());
                            disciplinaDAO.delete(disciplina);
                        });

                        System.out.println("Limpando professores...");
                        professorDAO.findAll().forEach(professor -> {
                            System.out.println("Removendo professor: " + professor.getNome());
                            professorDAO.delete(professor);
                        });

                        System.out.println("Limpando cursos...");
                        cursoDAO.findAll().forEach(curso -> {
                            System.out.println("Removendo curso: " + curso.getNome());
                            cursoDAO.delete(curso);
                        });

                        System.out.println("=== LIMPEZA CONCLUÍDA ===");
                        AlertaUtil.mostrarSucesso("Sucesso", "Todos os dados foram limpos com sucesso!");
                        atualizarEstatisticas();

                    } catch (Exception e) {
                        System.err.println("❌ Erro durante limpeza: " + e.getMessage());
                        AlertaUtil.mostrarErro("Erro", "Erro ao limpar dados: " + e.getMessage());
                    }
                }
            });
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro", "Erro: " + e.getMessage());
        }
    }

    @FXML
    private void listarTodasTurmas() {
        try {
            StringBuilder relatorio = new StringBuilder();
            relatorio.append("=== RELATÓRIO DE TURMAS ===\n\n");

            var turmas = turmaDAO.findAll();
            if (turmas.isEmpty()) {
                relatorio.append("Nenhuma turma cadastrada.\n");
            } else {
                for (var turma : turmas) {
                    relatorio.append("ID: ").append(turma.getId()).append("\n");
                    relatorio.append("Semestre: ").append(turma.getSemestre()).append("\n");
                    relatorio.append("Disciplina: ").append(turma.getDisciplina() != null ? turma.getDisciplina().getNome() : "Nenhuma").append("\n");
                    relatorio.append("Professor: ").append(turma.getProfessor() != null ? turma.getProfessor().getNome() : "Nenhum").append("\n");
                    relatorio.append("Horário: ").append(turma.getHorario()).append("\n");
                    relatorio.append("Curso: ").append(turma.getDisciplina() != null && turma.getDisciplina().getCurso() != null ?
                            turma.getDisciplina().getCurso().getNome() : "Nenhum").append("\n");
                    relatorio.append("------------------------\n");
                }
            }

            mostrarRelatorio("Relatório de Turmas", relatorio.toString());

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Gerar Relatório",
                    "Erro ao gerar relatório de turmas: " + e.getMessage());
        }
    }

    private void mostrarRelatorio(String titulo, String conteudo) {
        TextArea textArea = new TextArea(conteudo);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefSize(600, 400);

        ScrollPane scrollPane = new ScrollPane(textArea);
        scrollPane.setFitToWidth(true);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(scrollPane);
        alert.getDialogPane().setPrefSize(620, 450);
        alert.showAndWait();
    }

    @FXML
    private void mostrarSobre() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sobre o Sistema");
        alert.setHeaderText("Sistema de Gerenciamento Acadêmico");
        alert.setContentText(
                "Desenvolvido para a disciplina de Programação Orientada a Objetos III\n\n" +
                        "Centro Universitário Alfredo Nasser\n" +
                        "Engenharia de Software e Segurança da Informação\n\n" +
                        "Tecnologias: JavaFX, JPA/Hibernate, MVC\n" +
                        "Versão: 1.0.0"
        );
        alert.showAndWait();
    }

    @FXML
    private void sair() {
        try {
            // Fecha apenas a aplicação - DAOs não precisam ser fechados
            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            System.err.println("Erro ao fechar a aplicação: " + e.getMessage());
        }
    }

    // Método para atualizar estatísticas de outras telas
    public void refreshEstatisticas() {
        atualizarEstatisticas();
    }
}