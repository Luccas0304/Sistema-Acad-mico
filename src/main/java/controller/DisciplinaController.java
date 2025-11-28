package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Curso;
import model.Disciplina;
import dao.CursoDAO;
import dao.DisciplinaDAO;
import utils.AlertaUtil;
import utils.Validador;

import java.net.URL;
import java.util.List; // IMPORT ADICIONADO AQUI
import java.util.ResourceBundle;

public class DisciplinaController implements Initializable {

    @FXML private TextField txtNome;
    @FXML private TextArea txtDescricao;
    @FXML private ComboBox<Curso> comboCurso;
    @FXML private TableView<Disciplina> tabelaDisciplinas;
    @FXML private VBox containerErros;

    private DisciplinaDAO disciplinaDAO;
    private CursoDAO cursoDAO;
    private ObservableList<Disciplina> disciplinas;
    private ObservableList<Curso> cursos;
    private Disciplina disciplinaEmEdicao;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            disciplinaDAO = new DisciplinaDAO();
            cursoDAO = new CursoDAO();
            disciplinas = FXCollections.observableArrayList();
            cursos = FXCollections.observableArrayList();

            configurarCombos();
            configurarTabelaCompletamente();
            atualizarTabela();
            limparFormulario();

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro de Inicialização",
                    "Erro ao inicializar tela de disciplinas: " + e.getMessage());
        }
    }

    private void configurarCombos() {
        // Configura ComboBox de Cursos
        comboCurso.setItems(cursos);
        comboCurso.setCellFactory(param -> new ListCell<Curso>() {
            @Override
            protected void updateItem(Curso item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNome());
            }
        });
        comboCurso.setButtonCell(new ListCell<Curso>() {
            @Override
            protected void updateItem(Curso item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Selecione um curso" : item.getNome());
            }
        });

        carregarCursos();
    }

    private void carregarCursos() {
        try {
            cursos.clear();
            cursos.addAll(cursoDAO.findAll());
            System.out.println("✅ Carregados " + cursos.size() + " cursos no ComboBox");
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Carregar",
                    "Erro ao carregar cursos: " + e.getMessage());
        }
    }

    private void configurarTabelaCompletamente() {
        // Limpa todas as colunas existentes
        tabelaDisciplinas.getColumns().clear();

        // Coluna ID
        TableColumn<Disciplina, Long> colunaId = new TableColumn<>("ID");
        colunaId.setPrefWidth(80);
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Coluna Nome
        TableColumn<Disciplina, String> colunaNome = new TableColumn<>("Nome");
        colunaNome.setPrefWidth(200);
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        // Coluna Descrição
        TableColumn<Disciplina, String> colunaDescricao = new TableColumn<>("Descrição");
        colunaDescricao.setPrefWidth(250);
        colunaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        // Coluna Curso - CORRIGIDA PARA MOSTRAR O NOME DO CURSO
        TableColumn<Disciplina, String> colunaCurso = new TableColumn<>("Curso");
        colunaCurso.setPrefWidth(150);
        colunaCurso.setCellValueFactory(cellData -> {
            Disciplina disciplina = cellData.getValue();
            if (disciplina.getCurso() != null) {
                return new javafx.beans.property.SimpleStringProperty(disciplina.getCurso().getNome());
            } else {
                return new javafx.beans.property.SimpleStringProperty("Nenhum");
            }
        });

        // Coluna Ações
        TableColumn<Disciplina, Void> colunaAcoes = new TableColumn<>("Ações");
        colunaAcoes.setPrefWidth(150);
        colunaAcoes.setCellFactory(param -> new TableCell<Disciplina, Void>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnExcluir = new Button("Excluir");

            {
                btnEditar.setOnAction(event -> {
                    Disciplina disciplina = getTableView().getItems().get(getIndex());
                    editarDisciplina(disciplina);
                });

                btnExcluir.setOnAction(event -> {
                    Disciplina disciplina = getTableView().getItems().get(getIndex());
                    excluirDisciplina(disciplina);
                });

                btnEditar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px; -fx-pref-width: 60;");
                btnExcluir.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-pref-width: 60;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox botoes = new HBox(5, btnEditar, btnExcluir);
                    botoes.setStyle("-fx-alignment: center;");
                    setGraphic(botoes);
                }
            }
        });

        // Adiciona todas as colunas
        tabelaDisciplinas.getColumns().addAll(colunaId, colunaNome, colunaDescricao, colunaCurso, colunaAcoes);
        tabelaDisciplinas.setItems(disciplinas);

        // Listener para seleção
        tabelaDisciplinas.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selecionarDisciplina(newValue);
                    }
                });
    }

    @FXML
    private void atualizarTabela() {
        try {
            disciplinas.clear();
            List<Disciplina> disciplinasDoBanco = disciplinaDAO.findAll();

            // DEBUG: Verifica se as disciplinas têm curso carregado
            for (Disciplina disciplina : disciplinasDoBanco) {
                System.out.println("🔍 Disciplina: " + disciplina.getNome() +
                        " | Curso: " + (disciplina.getCurso() != null ? disciplina.getCurso().getNome() : "NULL"));
            }

            disciplinas.addAll(disciplinasDoBanco);
            tabelaDisciplinas.refresh();

            System.out.println("✅ Tabela atualizada com " + disciplinas.size() + " disciplinas");

        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar disciplinas: " + e.getMessage());
            e.printStackTrace();
            AlertaUtil.mostrarErro("Erro ao Atualizar",
                    "Erro ao carregar disciplinas: " + e.getMessage());
        }
    }

    @FXML
    private void novaDisciplina() {
        limparFormulario();
        txtNome.requestFocus();
    }

    @FXML
    private void salvarDisciplina() {
        if (!validarFormulario()) {
            return;
        }

        try {
            Disciplina disciplina = new Disciplina();
            disciplina.setNome(txtNome.getText().trim());
            disciplina.setDescricao(txtDescricao.getText().trim());
            disciplina.setCurso(comboCurso.getValue());

            System.out.println("💾 Salvando disciplina: " + disciplina.getNome());
            System.out.println("📚 Curso selecionado: " + (disciplina.getCurso() != null ? disciplina.getCurso().getNome() : "Nenhum"));

            if (disciplinaEmEdicao != null) {
                disciplina.setId(disciplinaEmEdicao.getId());
                disciplinaDAO.update(disciplina);
                AlertaUtil.mostrarSucesso("Sucesso", "Disciplina atualizada com sucesso!");
            } else {
                disciplinaDAO.create(disciplina);
                AlertaUtil.mostrarSucesso("Sucesso", "Disciplina criada com sucesso!");
            }

            // VERIFICAÇÃO APÓS SALVAR
            System.out.println("🔍 Verificando disciplina salva...");
            List<Disciplina> disciplinasRecentes = disciplinaDAO.findAll();
            if (!disciplinasRecentes.isEmpty()) {
                Disciplina ultimaDisciplina = disciplinasRecentes.get(disciplinasRecentes.size() - 1);
                if (ultimaDisciplina.getCurso() != null) {
                    System.out.println("✅ Última disciplina salva tem curso: " + ultimaDisciplina.getCurso().getNome());
                } else {
                    System.out.println("❌ Última disciplina salva NÃO tem curso associado!");
                }
            }

            limparFormulario();
            atualizarTabela();
            atualizarEstatisticasMain();

        } catch (Exception e) {
            System.err.println("❌ Erro ao salvar disciplina: " + e.getMessage());
            e.printStackTrace();
            AlertaUtil.mostrarErro("Erro ao Salvar",
                    "Erro ao salvar disciplina: " + e.getMessage());
        }
    }

    private void editarDisciplina(Disciplina disciplina) {
        if (disciplina != null) {
            disciplinaEmEdicao = disciplina;
            preencherFormulario(disciplina);
            System.out.println("✏️ Editando disciplina: " + disciplina.getNome());
        }
    }

    private void excluirDisciplina(Disciplina disciplina) {
        if (disciplina != null) {
            try {
                // .Verifica se há turmas associadas - USA O DAO PARA EVITAR LAZY LOADING
                if (!disciplinaDAO.podeExcluir(disciplina)) {
                    AlertaUtil.mostrarErro("Não é possível excluir",
                            "Esta disciplina está associada a turmas.\n\n" +
                                    "Para excluir esta disciplina, primeiro você precisa:\n" +
                                    "1. Remover todas as turmas associadas a esta disciplina\n" +
                                    "2. Acesse o cadastro de Turmas para fazer essa alteração");
                    return;
                }

                Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
                confirmacao.setTitle("Confirmação de Exclusão");
                confirmacao.setHeaderText("Excluir Disciplina");
                confirmacao.setContentText("Tem certeza que deseja excluir a disciplina: " + disciplina.getNome() + "?");

                confirmacao.showAndWait().ifPresent(resposta -> {
                    if (resposta == ButtonType.OK) {
                        try {
                            disciplinaDAO.delete(disciplina);
                            AlertaUtil.mostrarSucesso("Sucesso", "Disciplina excluída com sucesso!");
                            atualizarTabela();
                            limparFormulario();
                            atualizarEstatisticasMain();
                        } catch (Exception e) {
                            AlertaUtil.mostrarErro("Erro ao Excluir",
                                    "Erro ao excluir disciplina: " + e.getMessage());
                        }
                    }
                });
            } catch (Exception e) {
                AlertaUtil.mostrarErro("Erro",
                        "Erro ao verificar dependências: " + e.getMessage());
            }
        }
    }

    @FXML
    private void cancelar() {
        limparFormulario();
    }

    @FXML
    private void voltarParaPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) txtNome.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Sistema Acadêmico - Centro Universitário Alfredo Nasser");

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro de Navegação",
                    "Erro ao voltar para tela principal: " + e.getMessage());
        }
    }

    private void selecionarDisciplina(Disciplina disciplina) {
        disciplinaEmEdicao = disciplina;
        preencherFormulario(disciplina);
    }

    private void preencherFormulario(Disciplina disciplina) {
        txtNome.setText(disciplina.getNome());
        txtDescricao.setText(disciplina.getDescricao());
        comboCurso.setValue(disciplina.getCurso());
        System.out.println("📝 Preenchendo formulário - Curso: " + (disciplina.getCurso() != null ? disciplina.getCurso().getNome() : "Nenhum"));
    }

    private void limparFormulario() {
        txtNome.clear();
        txtDescricao.clear();
        comboCurso.setValue(null);
        disciplinaEmEdicao = null;
        limparErros();
        tabelaDisciplinas.getSelectionModel().clearSelection();
        System.out.println("🧹 Formulário limpo");
    }

    private boolean validarFormulario() {
        limparErros();
        boolean valido = true;

        if (!Validador.validarTexto(txtNome.getText(), 3, 100)) {
            adicionarErro("Nome deve ter entre 3 e 100 caracteres");
            valido = false;
        }

        if (!Validador.validarTexto(txtDescricao.getText(), 10, 500)) {
            adicionarErro("Descrição deve ter entre 10 e 500 caracteres");
            valido = false;
        }

        if (comboCurso.getValue() == null) {
            adicionarErro("Selecione um curso");
            valido = false;
        }

        return valido;
    }

    private void adicionarErro(String mensagem) {
        containerErros.setVisible(true);
        containerErros.setManaged(true);

        Label labelErro = new Label("• " + mensagem);
        labelErro.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
        containerErros.getChildren().add(labelErro);
    }

    private void limparErros() {
        containerErros.setVisible(false);
        containerErros.setManaged(false);
        containerErros.getChildren().clear();
    }

    private void atualizarEstatisticasMain() {
        try {
            MainController mainController = getMainController();
            if (mainController != null) {
                mainController.refreshEstatisticas();
            }
        } catch (Exception e) {
            System.err.println("Erro ao atualizar estatísticas: " + e.getMessage());
        }
    }

    private MainController getMainController() {
        try {
            Stage stage = (Stage) txtNome.getScene().getWindow();
            Scene scene = stage.getScene();
            if (scene != null && scene.getRoot() != null) {
                Object userData = scene.getRoot().getUserData();
                if (userData instanceof MainController) {
                    return (MainController) userData;
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao obter MainController: " + e.getMessage());
        }
        return null;
    }
}