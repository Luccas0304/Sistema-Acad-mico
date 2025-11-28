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
import model.Professor;
import dao.ProfessorDAO;
import utils.AlertaUtil;
import utils.Validador;

import java.net.URL;
import java.util.ResourceBundle;

public class ProfessorController implements Initializable {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private TextField txtFormacao;
    @FXML private TableView<Professor> tabelaProfessores;
    @FXML private VBox containerErros;

    private ProfessorDAO professorDAO;
    private ObservableList<Professor> professores;
    private Professor professorEmEdicao;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            professorDAO = new ProfessorDAO();
            professores = FXCollections.observableArrayList();

            configurarTabelaCompletamente();
            atualizarTabela();
            limparFormulario();

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro de Inicialização",
                    "Erro ao inicializar tela de professores: " + e.getMessage());
        }
    }

    private void configurarTabelaCompletamente() {
        // Limpa todas as colunas existentes
        tabelaProfessores.getColumns().clear();

        // Coluna ID
        TableColumn<Professor, Long> colunaId = new TableColumn<>("ID");
        colunaId.setPrefWidth(80);
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Coluna Nome
        TableColumn<Professor, String> colunaNome = new TableColumn<>("Nome");
        colunaNome.setPrefWidth(250);
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        // Coluna Email
        TableColumn<Professor, String> colunaEmail = new TableColumn<>("Email");
        colunaEmail.setPrefWidth(200);
        colunaEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Coluna Formação
        TableColumn<Professor, String> colunaFormacao = new TableColumn<>("Formação");
        colunaFormacao.setPrefWidth(250);
        colunaFormacao.setCellValueFactory(new PropertyValueFactory<>("formacao"));

        // Coluna Ações
        TableColumn<Professor, Void> colunaAcoes = new TableColumn<>("Ações");
        colunaAcoes.setPrefWidth(150);
        colunaAcoes.setCellFactory(param -> new TableCell<Professor, Void>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnExcluir = new Button("Excluir");

            {
                btnEditar.setOnAction(event -> {
                    Professor professor = getTableView().getItems().get(getIndex());
                    editarProfessor(professor);
                });

                btnExcluir.setOnAction(event -> {
                    Professor professor = getTableView().getItems().get(getIndex());
                    excluirProfessor(professor);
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
        tabelaProfessores.getColumns().addAll(colunaId, colunaNome, colunaEmail, colunaFormacao, colunaAcoes);
        tabelaProfessores.setItems(professores);

        // Listener para seleção
        tabelaProfessores.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selecionarProfessor(newValue);
                    }
                });
    }

    @FXML
    private void atualizarTabela() {
        try {
            professores.clear();
            professores.addAll(professorDAO.findAll());
            tabelaProfessores.refresh();
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Atualizar",
                    "Erro ao carregar professores: " + e.getMessage());
        }
    }

    @FXML
    private void novoProfessor() {
        limparFormulario();
        txtNome.requestFocus();
    }

    @FXML
    private void salvarProfessor() {
        if (!validarFormulario()) {
            return;
        }

        try {
            Professor professor = new Professor();
            professor.setNome(txtNome.getText().trim());
            professor.setEmail(txtEmail.getText().trim());
            professor.setFormacao(txtFormacao.getText().trim());

            if (professorEmEdicao != null) {
                professor.setId(professorEmEdicao.getId());
                professorDAO.update(professor);
                AlertaUtil.mostrarSucesso("Sucesso", "Professor atualizado com sucesso!");
            } else {
                Professor professorExistente = professorDAO.findByEmail(professor.getEmail());
                if (professorExistente != null) {
                    AlertaUtil.mostrarErro("Email Duplicado",
                            "Já existe um professor cadastrado com este email.");
                    return;
                }

                professorDAO.create(professor);
                AlertaUtil.mostrarSucesso("Sucesso", "Professor criado com sucesso!");
            }

            limparFormulario();
            atualizarTabela();
            atualizarEstatisticasMain();

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Salvar",
                    "Erro ao salvar professor: " + e.getMessage());
        }
    }

    private void editarProfessor(Professor professor) {
        if (professor != null) {
            professorEmEdicao = professor;
            preencherFormulario(professor);
        }
    }

    private void excluirProfessor(Professor professor) {
        if (professor != null) {
            try {
                // USA O DAO PARA VERIFICAR DEPENDÊNCIAS - EVITA LAZY LOADING
                boolean podeExcluir = professorDAO.podeExcluir(professor);

                if (!podeExcluir) {
                    AlertaUtil.mostrarErro("Não é possível excluir",
                            "Este professor está associado a disciplinas ou turmas.\n\n" +
                                    "Para excluir este professor, primeiro você precisa:\n" +
                                    "1. Remover o professor de todas as disciplinas\n" +
                                    "2. Remover o professor de todas as turmas");
                    return;
                }

                Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
                confirmacao.setTitle("Confirmação de Exclusão");
                confirmacao.setHeaderText("Excluir Professor");
                confirmacao.setContentText("Tem certeza que deseja excluir o professor: " +
                        professor.getNome() + "?");

                confirmacao.showAndWait().ifPresent(resposta -> {
                    if (resposta == ButtonType.OK) {
                        try {
                            professorDAO.delete(professor);
                            AlertaUtil.mostrarSucesso("Sucesso", "Professor excluído com sucesso!");
                            atualizarTabela();
                            limparFormulario();
                            atualizarEstatisticasMain();
                        } catch (Exception e) {
                            AlertaUtil.mostrarErro("Erro ao Excluir",
                                    "Erro ao excluir professor: " + e.getMessage());
                        }
                    }
                });
            } catch (Exception e) {
                AlertaUtil.mostrarErro("Erro",
                        "Erro ao verificar dependências do professor: " + e.getMessage());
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

    private void selecionarProfessor(Professor professor) {
        professorEmEdicao = professor;
        preencherFormulario(professor);
    }

    private void preencherFormulario(Professor professor) {
        txtNome.setText(professor.getNome());
        txtEmail.setText(professor.getEmail());
        txtFormacao.setText(professor.getFormacao());
    }

    private void limparFormulario() {
        txtNome.clear();
        txtEmail.clear();
        txtFormacao.clear();
        professorEmEdicao = null;
        limparErros();
        tabelaProfessores.getSelectionModel().clearSelection();
    }

    private boolean validarFormulario() {
        limparErros();
        boolean valido = true;

        if (!Validador.validarTexto(txtNome.getText(), 3, 100)) {
            adicionarErro("Nome deve ter entre 3 e 100 caracteres");
            valido = false;
        }

        if (!Validador.validarEmail(txtEmail.getText())) {
            adicionarErro("Email deve ser válido (exemplo@universidade.com)");
            valido = false;
        }

        if (!Validador.validarTexto(txtFormacao.getText(), 5, 100)) {
            adicionarErro("Formação deve ter entre 5 e 100 caracteres");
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

    // .REMOVIDO O MÉTODO fechar() - NÃO É MAIS NECESSÁRIO
}