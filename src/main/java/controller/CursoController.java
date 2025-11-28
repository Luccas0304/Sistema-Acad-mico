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
import dao.CursoDAO;
import utils.AlertaUtil;
import utils.Validador;

import java.net.URL;
import java.util.ResourceBundle;

public class CursoController implements Initializable {

    @FXML private TextField txtNome;
    @FXML private TextField txtCargaHoraria;
    @FXML private TableView<Curso> tabelaCursos;
    @FXML private VBox containerErros;

    private CursoDAO cursoDAO;
    private ObservableList<Curso> cursos;
    private Curso cursoEmEdicao;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            cursoDAO = new CursoDAO();
            cursos = FXCollections.observableArrayList();

            configurarTabelaCompletamente();
            atualizarTabela();
            limparFormulario();

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro de Inicialização",
                    "Erro ao inicializar tela de cursos: " + e.getMessage());
        }
    }

    private void configurarTabelaCompletamente() {
        // Limpa todas as colunas existentes
        tabelaCursos.getColumns().clear();

        // Coluna ID
        TableColumn<Curso, Long> colunaId = new TableColumn<>("ID");
        colunaId.setPrefWidth(80);
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Coluna Nome
        TableColumn<Curso, String> colunaNome = new TableColumn<>("Nome");
        colunaNome.setPrefWidth(300);
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        // Coluna Carga Horária
        TableColumn<Curso, Integer> colunaCargaHoraria = new TableColumn<>("Carga Horária");
        colunaCargaHoraria.setPrefWidth(150);
        colunaCargaHoraria.setCellValueFactory(new PropertyValueFactory<>("cargaHoraria"));

        // Coluna Ações
        TableColumn<Curso, Void> colunaAcoes = new TableColumn<>("Ações");
        colunaAcoes.setPrefWidth(150);
        colunaAcoes.setCellFactory(param -> new TableCell<Curso, Void>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnExcluir = new Button("Excluir");

            {
                btnEditar.setOnAction(event -> {
                    Curso curso = getTableView().getItems().get(getIndex());
                    editarCurso(curso);
                });

                btnExcluir.setOnAction(event -> {
                    Curso curso = getTableView().getItems().get(getIndex());
                    excluirCurso(curso);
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
        tabelaCursos.getColumns().addAll(colunaId, colunaNome, colunaCargaHoraria, colunaAcoes);
        tabelaCursos.setItems(cursos);

        // Listener para seleção
        tabelaCursos.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selecionarCurso(newValue);
                    }
                });
    }

    @FXML
    private void atualizarTabela() {
        try {
            cursos.clear();
            cursos.addAll(cursoDAO.findAll());
            tabelaCursos.refresh();
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Atualizar",
                    "Erro ao carregar cursos: " + e.getMessage());
        }
    }

    @FXML
    private void novoCurso() {
        limparFormulario();
        txtNome.requestFocus();
    }

    @FXML
    private void salvarCurso() {
        if (!validarFormulario()) {
            return;
        }

        try {
            Curso curso = new Curso();
            curso.setNome(txtNome.getText().trim());
            curso.setCargaHoraria(Integer.parseInt(txtCargaHoraria.getText().trim()));

            if (cursoEmEdicao != null) {
                curso.setId(cursoEmEdicao.getId());
                cursoDAO.update(curso);
                AlertaUtil.mostrarSucesso("Sucesso", "Curso atualizado com sucesso!");
            } else {
                cursoDAO.create(curso);
                AlertaUtil.mostrarSucesso("Sucesso", "Curso criado com sucesso!");
            }

            limparFormulario();
            atualizarTabela();
            atualizarEstatisticasMain();

        } catch (NumberFormatException e) {
            AlertaUtil.mostrarErro("Erro de Formato", "Carga horária deve ser um número válido.");
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao Salvar",
                    "Erro ao salvar curso: " + e.getMessage());
        }
    }

    private void editarCurso(Curso curso) {
        if (curso != null) {
            cursoEmEdicao = curso;
            preencherFormulario(curso);
        }
    }

    private void excluirCurso(Curso curso) {
        if (curso != null) {
            try {
                // Verifica se o curso tem disciplinas antes de excluir
                // USANDO O DAO PARA EVITAR LAZY LOADING
                boolean temDisciplinas = !cursoDAO.podeExcluir(curso);

                if (temDisciplinas) {
                    AlertaUtil.mostrarErro("Não é possível excluir",
                            "Este curso possui disciplinas associadas.\n\n" +
                                    "Para excluir este curso, primeiro você precisa:\n" +
                                    "1. Remover ou transferir todas as disciplinas deste curso\n" +
                                    "2. Acesse o cadastro de Disciplinas para fazer essa alteração");
                    return;
                }

                Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
                confirmacao.setTitle("Confirmação de Exclusão");
                confirmacao.setHeaderText("Excluir Curso");
                confirmacao.setContentText("Tem certeza que deseja excluir o curso: " + curso.getNome() + "?");

                confirmacao.showAndWait().ifPresent(resposta -> {
                    if (resposta == ButtonType.OK) {
                        try {
                            cursoDAO.delete(curso);
                            AlertaUtil.mostrarSucesso("Sucesso", "Curso excluído com sucesso!");
                            atualizarTabela();
                            limparFormulario();
                            atualizarEstatisticasMain();
                        } catch (Exception e) {
                            // Log detalhado do erro
                            System.err.println("=== ERRO DETALHADO NA EXCLUSÃO ===");
                            e.printStackTrace();
                            System.err.println("Mensagem: " + e.getMessage());
                            if (e.getCause() != null) {
                                System.err.println("Causa: " + e.getCause().getMessage());
                            }
                            System.err.println("===================================");

                            AlertaUtil.mostrarErro("Erro ao Excluir", e.getMessage());
                        }
                    }
                });
            } catch (Exception e) {
                AlertaUtil.mostrarErro("Erro",
                        "Erro ao verificar dependências do curso: " + e.getMessage());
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

    private void selecionarCurso(Curso curso) {
        cursoEmEdicao = curso;
        preencherFormulario(curso);
    }

    private void preencherFormulario(Curso curso) {
        txtNome.setText(curso.getNome());
        txtCargaHoraria.setText(String.valueOf(curso.getCargaHoraria()));
    }

    private void limparFormulario() {
        txtNome.clear();
        txtCargaHoraria.clear();
        cursoEmEdicao = null;
        limparErros();
        tabelaCursos.getSelectionModel().clearSelection();
    }

    private boolean validarFormulario() {
        limparErros();
        boolean valido = true;

        if (!Validador.validarTexto(txtNome.getText(), 3, 100)) {
            adicionarErro("Nome deve ter entre 3 e 100 caracteres");
            valido = false;
        }

        try {
            int cargaHoraria = Integer.parseInt(txtCargaHoraria.getText().trim());
            if (!Validador.validarNumeroPositivo(cargaHoraria)) {
                adicionarErro("Carga horária deve ser um número positivo");
                valido = false;
            }
        } catch (NumberFormatException e) {
            adicionarErro("Carga horária deve ser um número válido");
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