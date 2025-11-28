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
import javafx.application.Platform;
import model.Disciplina;
import model.Professor;
import model.Turma;
import dao.DisciplinaDAO;
import dao.ProfessorDAO;
import dao.TurmaDAO;
import utils.AlertaUtil;
import utils.Validador;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class TurmaController implements Initializable {

    @FXML private TextField txtSemestre;
    @FXML private TextField txtHorario;
    @FXML private ComboBox<Disciplina> comboDisciplina;
    @FXML private ComboBox<Professor> comboProfessor;
    @FXML private TableView<Turma> tabelaTurmas;
    @FXML private VBox containerErros;
    @FXML private VBox containerInfo;
    @FXML private Label lblInfo;

    private TurmaDAO turmaDAO;
    private DisciplinaDAO disciplinaDAO;
    private ProfessorDAO professorDAO;
    private ObservableList<Turma> turmas;
    private ObservableList<Disciplina> disciplinas;
    private ObservableList<Professor> professores;
    private Turma turmaEmEdicao;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            turmaDAO = new TurmaDAO();
            disciplinaDAO = new DisciplinaDAO();
            professorDAO = new ProfessorDAO();

            turmas = FXCollections.observableArrayList();
            disciplinas = FXCollections.observableArrayList();
            professores = FXCollections.observableArrayList();

            System.out.println("=== INICIANDO CONTROLLER DE TURMAS ===");

            // PRIMEIRO: Configurar a tabela (antes de carregar dados)
            configurarTabelaCompletamente();

            // SEGUNDO: Carregar combos
            configurarCombos();

            // TERCEIRO: Carregar dados na tabela
            atualizarTabela();

            // QUARTO: Verificar entidades carregadas
            verificarEntidadesCarregadas();

            limparFormulario();
            configurarListeners();

            // Listener para debug da lista
            turmas.addListener((javafx.collections.ListChangeListener.Change<? extends Turma> change) -> {
                System.out.println("🔄 Mudança detectada na ObservableList:");
                while (change.next()) {
                    if (change.wasAdded()) {
                        System.out.println("   ✅ Itens adicionados: " + change.getAddedSize());
                        for (Turma turma : change.getAddedSubList()) {
                            System.out.println("      - " + turma.getSemestre() + " (ID: " + turma.getId() + ")");
                        }
                    }
                    if (change.wasRemoved()) {
                        System.out.println("   ❌ Itens removidos: " + change.getRemovedSize());
                    }
                }
            });

            // Verificação final
            verificarEstadoTabela();

            // Teste de salvamento imediato
            Platform.runLater(() -> {
                testeSalvamentoImediato();
            });

            System.out.println("✅ Controller de turmas inicializado com sucesso");

        } catch (Exception e) {
            System.err.println("❌ Erro crítico na inicialização: " + e.getMessage());
            e.printStackTrace();
            AlertaUtil.mostrarErro("Erro de Inicialização",
                    "Erro ao inicializar tela de turmas: " + e.getMessage());
        }
    }

    // MÉTODO CORRIGIDO - fora do initialize()
    private void verificarEntidadesCarregadas() {
        System.out.println("\n=== VERIFICAÇÃO DE ENTIDADES CARREGADAS ===");

        for (Turma turma : turmas) {
            System.out.println("🔍 Verificando turma: " + turma.getSemestre());

            try {
                if (turma.getDisciplina() != null) {
                    System.out.println("   ✅ Disciplina: " + turma.getDisciplina().getNome());
                    if (turma.getDisciplina().getCurso() != null) {
                        System.out.println("   ✅ Curso: " + turma.getDisciplina().getCurso().getNome());
                    } else {
                        System.out.println("   ⚠️ Curso: NULL");
                    }
                } else {
                    System.out.println("   ⚠️ Disciplina: NULL");
                }

                if (turma.getProfessor() != null) {
                    System.out.println("   ✅ Professor: " + turma.getProfessor().getNome());
                } else {
                    System.out.println("   ⚠️ Professor: NULL");
                }
            } catch (Exception e) {
                System.err.println("   ❌ Erro LazyInitialization: " + e.getMessage());
            }
        }
        System.out.println("===========================================\n");
    }

    // ... (todos os outros métodos permanecem EXATAMENTE como estão no seu código anterior)
    // Mantenha todos os outros métodos que você já tem

    private void configurarCombos() {
        // Configura ComboBox de Disciplinas
        comboDisciplina.setItems(disciplinas);
        comboDisciplina.setCellFactory(param -> new ListCell<Disciplina>() {
            @Override
            protected void updateItem(Disciplina item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getCurso() == null) {
                    setText(null);
                } else {
                    setText(item.getNome() + " - " + item.getCurso().getNome());
                }
            }
        });
        comboDisciplina.setButtonCell(new ListCell<Disciplina>() {
            @Override
            protected void updateItem(Disciplina item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getCurso() == null) {
                    setText("Selecione uma disciplina");
                } else {
                    setText(item.getNome() + " - " + item.getCurso().getNome());
                }
            }
        });

        // Configura ComboBox de Professores
        comboProfessor.setItems(professores);
        comboProfessor.setCellFactory(param -> new ListCell<Professor>() {
            @Override
            protected void updateItem(Professor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNome() + " - " + item.getFormacao());
                }
            }
        });
        comboProfessor.setButtonCell(new ListCell<Professor>() {
            @Override
            protected void updateItem(Professor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Selecione um professor");
                } else {
                    setText(item.getNome() + " - " + item.getFormacao());
                }
            }
        });

        carregarDisciplinas();
        carregarProfessores();
    }

    private void configurarTabelaCompletamente() {
        try {
            System.out.println("🔧 Iniciando configuração da tabela...");

            // LIMPA completamente a tabela antes de configurar
            tabelaTurmas.getColumns().clear();

            // Configura a ObservableList na tabela
            tabelaTurmas.setItems(turmas);
            System.out.println("   ✅ ObservableList vinculada à tabela");

            // Coluna ID
            TableColumn<Turma, Long> colunaId = new TableColumn<>("ID");
            colunaId.setPrefWidth(80);
            colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colunaId.setStyle("-fx-alignment: CENTER;");

            // Coluna Semestre
            TableColumn<Turma, String> colunaSemestre = new TableColumn<>("Semestre");
            colunaSemestre.setPrefWidth(120);
            colunaSemestre.setCellValueFactory(new PropertyValueFactory<>("semestre"));

            // Coluna Disciplina
            TableColumn<Turma, String> colunaDisciplina = new TableColumn<>("Disciplina");
            colunaDisciplina.setPrefWidth(200);
            colunaDisciplina.setCellValueFactory(cellData -> {
                Turma turma = cellData.getValue();
                try {
                    if (turma.getDisciplina() != null) {
                        return new javafx.beans.property.SimpleStringProperty(turma.getDisciplina().getNome());
                    } else {
                        return new javafx.beans.property.SimpleStringProperty("Nenhuma");
                    }
                } catch (Exception e) {
                    System.err.println("❌ Erro ao acessar disciplina: " + e.getMessage());
                    return new javafx.beans.property.SimpleStringProperty("Erro");
                }
            });

            // Coluna Professor
            TableColumn<Turma, String> colunaProfessor = new TableColumn<>("Professor");
            colunaProfessor.setPrefWidth(200);
            colunaProfessor.setCellValueFactory(cellData -> {
                Turma turma = cellData.getValue();
                try {
                    if (turma.getProfessor() != null) {
                        return new javafx.beans.property.SimpleStringProperty(turma.getProfessor().getNome());
                    } else {
                        return new javafx.beans.property.SimpleStringProperty("Nenhum");
                    }
                } catch (Exception e) {
                    System.err.println("❌ Erro ao acessar professor: " + e.getMessage());
                    return new javafx.beans.property.SimpleStringProperty("Erro");
                }
            });

            // Coluna Horário
            TableColumn<Turma, String> colunaHorario = new TableColumn<>("Horário");
            colunaHorario.setPrefWidth(150);
            colunaHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));

            // Coluna Curso - COM TRATAMENTO DE ERRO
            TableColumn<Turma, String> colunaCurso = new TableColumn<>("Curso");
            colunaCurso.setPrefWidth(150);
            colunaCurso.setCellValueFactory(cellData -> {
                Turma turma = cellData.getValue();
                try {
                    if (turma.getDisciplina() != null && turma.getDisciplina().getCurso() != null) {
                        return new javafx.beans.property.SimpleStringProperty(turma.getDisciplina().getCurso().getNome());
                    } else {
                        return new javafx.beans.property.SimpleStringProperty("Nenhum");
                    }
                } catch (Exception e) {
                    System.err.println("❌ Erro LazyInitialization na coluna Curso: " + e.getMessage());
                    return new javafx.beans.property.SimpleStringProperty("Erro Lazy");
                }
            });

            // Coluna Ações
            TableColumn<Turma, Void> colunaAcoes = new TableColumn<>("Ações");
            colunaAcoes.setPrefWidth(150);
            colunaAcoes.setCellFactory(param -> new TableCell<Turma, Void>() {
                private final Button btnEditar = new Button("Editar");
                private final Button btnExcluir = new Button("Excluir");

                {
                    btnEditar.setOnAction(event -> {
                        Turma turma = getTableView().getItems().get(getIndex());
                        editarTurma(turma);
                    });

                    btnExcluir.setOnAction(event -> {
                        Turma turma = getTableView().getItems().get(getIndex());
                        excluirTurma(turma);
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

            // ADICIONA as colunas na tabela
            tabelaTurmas.getColumns().addAll(
                    colunaId, colunaSemestre, colunaDisciplina,
                    colunaProfessor, colunaHorario, colunaCurso, colunaAcoes
            );

            System.out.println("✅ Colunas adicionadas: " + tabelaTurmas.getColumns().size());
            System.out.println("✅ Configuração da tabela concluída");

            // Listener para debug de seleção
            tabelaTurmas.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) {
                            System.out.println("🎯 Turma selecionada na tabela: " + newValue.getSemestre());
                            selecionarTurma(newValue);
                        }
                    });

        } catch (Exception e) {
            System.err.println("❌ Erro crítico ao configurar tabela: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void configurarListeners() {
        txtSemestre.textProperty().addListener((observable, oldValue, newValue) -> verificarConflito());
        txtHorario.textProperty().addListener((observable, oldValue, newValue) -> verificarConflito());
        comboProfessor.valueProperty().addListener((observable, oldValue, newValue) -> verificarConflito());
    }

    private void carregarDisciplinas() {
        try {
            disciplinas.clear();
            List<Disciplina> disciplinasDoBanco = disciplinaDAO.findAll();

            // VERIFICA se as disciplinas têm curso carregado
            for (Disciplina disciplina : disciplinasDoBanco) {
                try {
                    // Tenta acessar o curso para forçar o carregamento
                    if (disciplina.getCurso() != null) {
                        String nomeCurso = disciplina.getCurso().getNome();
                        System.out.println("   ✅ Disciplina com curso carregado: " + disciplina.getNome() + " - " + nomeCurso);
                    } else {
                        System.out.println("   ⚠️ Disciplina sem curso: " + disciplina.getNome());
                    }
                } catch (Exception e) {
                    System.err.println("   ❌ Erro ao acessar curso da disciplina " + disciplina.getNome() + ": " + e.getMessage());
                }
            }

            disciplinas.addAll(disciplinasDoBanco);
            System.out.println("✅ Carregadas " + disciplinas.size() + " disciplinas no ComboBox");

        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar disciplinas: " + e.getMessage());
            e.printStackTrace();
            AlertaUtil.mostrarErro("Erro ao Carregar",
                    "Erro ao carregar disciplinas: " + e.getMessage());
        }
    }

    private void carregarProfessores() {
        try {
            professores.clear();
            List<Professor> professoresDoBanco = professorDAO.findAll();
            professores.addAll(professoresDoBanco);
            System.out.println("✅ Carregados " + professores.size() + " professores no ComboBox");

            // DEBUG: Verifica os professores carregados
            for (Professor professor : professores) {
                System.out.println("   - Professor: " + professor.getNome() +
                        " | Formação: " + professor.getFormacao());
            }
        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar professores: " + e.getMessage());
            e.printStackTrace();
            AlertaUtil.mostrarErro("Erro ao Carregar",
                    "Erro ao carregar professores: " + e.getMessage());
        }
    }

    @FXML
    private void atualizarTabela() {
        try {
            System.out.println("🔄 Iniciando atualização da tabela...");

            // Limpa a lista atual
            turmas.clear();

            // Carrega os dados do banco
            List<Turma> turmasDoBanco = turmaDAO.findAll();

            System.out.println("📦 Turmas retornadas do DAO: " + turmasDoBanco.size());

            // Adiciona à ObservableList
            turmas.addAll(turmasDoBanco);

            // DEBUG: Verifica o estado da tabela
            System.out.println("📊 Estado da TableView:");
            System.out.println("   - Colunas: " + tabelaTurmas.getColumns().size());
            System.out.println("   - Items na ObservableList: " + turmas.size());
            System.out.println("   - Items na TableView: " + tabelaTurmas.getItems().size());

            // Força o refresh da tabela
            tabelaTurmas.refresh();

            // Verificação final
            if (turmas.isEmpty()) {
                System.out.println("ℹ️  Nenhuma turma encontrada no banco de dados");
            } else {
                System.out.println("✅ Tabela atualizada com " + turmas.size() + " turmas");
            }

        } catch (Exception e) {
            System.err.println("❌ Erro ao atualizar tabela: " + e.getMessage());
            e.printStackTrace();
            AlertaUtil.mostrarErro("Erro",
                    "Não foi possível carregar as turmas: " + e.getMessage());
        }
    }

    @FXML
    private void novaTurma() {
        limparFormulario();
        txtSemestre.requestFocus();
        System.out.println("🆕 Nova turma - formulário limpo");
    }

    @FXML
    private void salvarTurma() {
        System.out.println("\n💾 INICIANDO PROCESSO DE SALVAMENTO");

        if (!validarFormulario()) {
            System.out.println("❌ Validação do formulário falhou");
            return;
        }

        System.out.println("✅ Formulário validado com sucesso");

        if (verificarConflito()) {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Conflito de Horário");
            confirmacao.setHeaderText("Conflito de horário detectado");
            confirmacao.setContentText("Existe um conflito de horário para este professor. " +
                    "Deseja continuar mesmo assim?");

            confirmacao.showAndWait().ifPresent(resposta -> {
                if (resposta != ButtonType.OK) {
                    System.out.println("❌ Usuário cancelou devido a conflito de horário");
                    return;
                }
            });
        }

        try {
            Turma turma = new Turma();
            turma.setSemestre(txtSemestre.getText().trim());
            turma.setHorario(txtHorario.getText().trim());
            turma.setDisciplina(comboDisciplina.getValue());
            turma.setProfessor(comboProfessor.getValue());

            System.out.println("🎯 DADOS DA TURMA ANTES DE SALVAR:");
            System.out.println("   - Semestre: " + turma.getSemestre());
            System.out.println("   - Horário: " + turma.getHorario());
            System.out.println("   - Disciplina: " + (turma.getDisciplina() != null ?
                    turma.getDisciplina().getNome() + " (ID: " + turma.getDisciplina().getId() + ")" : "NULL"));
            System.out.println("   - Professor: " + (turma.getProfessor() != null ?
                    turma.getProfessor().getNome() + " (ID: " + turma.getProfessor().getId() + ")" : "NULL"));

            // VERIFICAÇÃO CRÍTICA - os objetos estão carregados?
            if (turma.getDisciplina() != null && turma.getDisciplina().getId() == null) {
                System.out.println("⚠️ AVISO: Disciplina sem ID!");
            }
            if (turma.getProfessor() != null && turma.getProfessor().getId() == null) {
                System.out.println("⚠️ AVISO: Professor sem ID!");
            }

            if (turmaEmEdicao != null) {
                turma.setId(turmaEmEdicao.getId());
                System.out.println("🔄 ATUALIZANDO TURMA EXISTENTE (ID: " + turma.getId() + ")");
                turmaDAO.update(turma);
                AlertaUtil.mostrarSucesso("Sucesso", "Turma atualizada com sucesso!");

                // Atualiza na lista local
                int index = turmas.indexOf(turmaEmEdicao);
                if (index >= 0) {
                    turmas.set(index, turma);
                    System.out.println("✅ Turma atualizada na lista local na posição: " + index);
                }
            } else {
                System.out.println("🆕 CRIANDO NOVA TURMA");
                turmaDAO.create(turma);
                AlertaUtil.mostrarSucesso("Sucesso", "Turma criada com sucesso!");

                // Adiciona na lista local
                turmas.add(turma);
                System.out.println("✅ Turma adicionada na lista local");
                System.out.println("📊 Tamanho da lista agora: " + turmas.size());
            }

            // VERIFICAÇÃO IMEDIATA APÓS SALVAR
            System.out.println("🔍 VERIFICANDO SE TURMA FOI SALVA:");
            turmaDAO.verificarBancoDiretamente();

            List<Turma> turmasAposSalvar = turmaDAO.findAll();
            System.out.println("   - Total de turmas no banco: " + turmasAposSalvar.size());

            if (!turmasAposSalvar.isEmpty()) {
                Turma ultimaTurma = turmasAposSalvar.get(turmasAposSalvar.size() - 1);
                System.out.println("   - Última turma: " + ultimaTurma.getSemestre() +
                        " | Disciplina: " + (ultimaTurma.getDisciplina() != null ? ultimaTurma.getDisciplina().getNome() : "NULL"));
            }

            // DEBUG: Verifica o estado atual da lista
            System.out.println("📊 ESTADO DA LISTA APÓS SALVAR:");
            System.out.println("   - Turmas na ObservableList: " + turmas.size());
            System.out.println("   - Items na TableView: " + tabelaTurmas.getItems().size());

            // Força o refresh da tabela
            tabelaTurmas.refresh();
            System.out.println("🔄 Tabela refresh executado");

            limparFormulario();
            atualizarEstatisticasMain();

            System.out.println("🎉 PROCESSO DE SALVAMENTO CONCLUÍDO");

        } catch (Exception e) {
            System.err.println("❌ Erro ao salvar turma: " + e.getMessage());
            e.printStackTrace();
            AlertaUtil.mostrarErro("Erro ao Salvar",
                    "Erro ao salvar turma: " + e.getMessage());
        }
    }

    @FXML
    private boolean verificarConflito() {
        try {
            String semestre = txtSemestre.getText().trim();
            String horario = txtHorario.getText().trim();
            Professor professor = comboProfessor.getValue();

            if (semestre.isEmpty() || horario.isEmpty() || professor == null) {
                containerInfo.setVisible(false);
                containerInfo.setManaged(false);
                return false;
            }

            Long turmaId = turmaEmEdicao != null ? turmaEmEdicao.getId() : null;
            boolean conflito = turmaDAO.hasConflitoHorario(horario, semestre, professor.getId(), turmaId);

            if (conflito) {
                containerInfo.setVisible(true);
                containerInfo.setManaged(true);
                lblInfo.setText("⚠️ Conflito de horário detectado para este professor!");
                lblInfo.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                return true;
            } else {
                containerInfo.setVisible(true);
                containerInfo.setManaged(true);
                lblInfo.setText("✓ Horário disponível para este professor");
                lblInfo.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                return false;
            }

        } catch (Exception e) {
            System.err.println("Erro ao verificar conflito: " + e.getMessage());
            return false;
        }
    }

    private void editarTurma(Turma turma) {
        if (turma != null) {
            turmaEmEdicao = turma;
            preencherFormulario(turma);
            System.out.println("✏️ Editando turma: " + turma.getSemestre());
        }
    }

    private void excluirTurma(Turma turma) {
        if (turma != null) {
            try {
                Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
                confirmacao.setTitle("Confirmação de Exclusão");
                confirmacao.setHeaderText("Excluir Turma");
                confirmacao.setContentText("Tem certeza que deseja excluir a turma: " +
                        (turma.getDisciplina() != null ? turma.getDisciplina().getNome() : "Turma") +
                        " - " + turma.getSemestre() + "?");

                confirmacao.showAndWait().ifPresent(resposta -> {
                    if (resposta == ButtonType.OK) {
                        try {
                            turmaDAO.delete(turma);
                            AlertaUtil.mostrarSucesso("Sucesso", "Turma excluída com sucesso!");
                            atualizarTabela();
                            limparFormulario();
                            atualizarEstatisticasMain();
                        } catch (Exception e) {
                            System.err.println("❌ Erro ao excluir turma: " + e.getMessage());
                            e.printStackTrace();
                            AlertaUtil.mostrarErro("Erro ao Excluir",
                                    "Erro ao excluir turma: " + e.getMessage());
                        }
                    }
                });
            } catch (Exception e) {
                AlertaUtil.mostrarErro("Erro",
                        "Erro ao excluir turma: " + e.getMessage());
            }
        }
    }

    @FXML
    private void cancelar() {
        limparFormulario();
        System.out.println("❌ Operação cancelada");
    }

    @FXML
    private void voltarParaPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) txtSemestre.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Sistema Acadêmico - Centro Universitário Alfredo Nasser");

        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro de Navegação",
                    "Erro ao voltar para tela principal: " + e.getMessage());
        }
    }

    private void selecionarTurma(Turma turma) {
        turmaEmEdicao = turma;
        preencherFormulario(turma);
    }

    private void preencherFormulario(Turma turma) {
        txtSemestre.setText(turma.getSemestre());
        txtHorario.setText(turma.getHorario());
        comboDisciplina.setValue(turma.getDisciplina());
        comboProfessor.setValue(turma.getProfessor());

        System.out.println("📝 Preenchendo formulário - Disciplina: " +
                (turma.getDisciplina() != null ? turma.getDisciplina().getNome() : "Nenhuma") +
                " | Professor: " + (turma.getProfessor() != null ? turma.getProfessor().getNome() : "Nenhum"));

        verificarConflito();
    }

    private void limparFormulario() {
        txtSemestre.clear();
        txtHorario.clear();
        comboDisciplina.setValue(null);
        comboProfessor.setValue(null);
        turmaEmEdicao = null;
        limparErros();
        limparInfo();
        tabelaTurmas.getSelectionModel().clearSelection();
        System.out.println("🧹 Formulário limpo");
    }

    private boolean validarFormulario() {
        limparErros();
        boolean valido = true;

        if (!Validador.validarSemestre(txtSemestre.getText())) {
            adicionarErro("Semestre deve estar no formato: 2024.1 ou 2024/1");
            valido = false;
        }

        if (!Validador.validarHorario(txtHorario.getText())) {
            adicionarErro("Horário deve ser informado (ex: Segunda 14:00-16:00)");
            valido = false;
        }

        if (comboDisciplina.getValue() == null) {
            adicionarErro("Selecione uma disciplina");
            valido = false;
        }

        if (comboProfessor.getValue() == null) {
            adicionarErro("Selecione um professor");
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
        containerErros.getChildren().clear();
        containerErros.setVisible(false);
        containerErros.setManaged(false);
    }

    private void limparInfo() {
        containerInfo.setVisible(false);
        containerInfo.setManaged(false);
        lblInfo.setText("");
    }

    private void atualizarEstatisticasMain() {
        try {
            // Busca o controller principal se existir
            Stage stage = (Stage) txtSemestre.getScene().getWindow();
            if (stage.getScene().getRoot().getUserData() != null) {
                Object controller = stage.getScene().getRoot().getUserData();
                if (controller.getClass().getSimpleName().equals("MainController")) {
                    // Chama método de atualização do MainController via reflexão
                    controller.getClass().getMethod("atualizarEstatisticas").invoke(controller);
                }
            }
        } catch (Exception e) {
            // Ignora erros - não é crítico
            System.out.println("Não foi possível atualizar estatísticas principais");
        }
    }

    private void verificarEstadoTabela() {
        System.out.println("\n=== VERIFICAÇÃO DO ESTADO DA TABELA ===");
        System.out.println("Colunas na tabela: " + tabelaTurmas.getColumns().size());
        System.out.println("Items na ObservableList: " + turmas.size());
        System.out.println("Items na TableView: " + tabelaTurmas.getItems().size());
        System.out.println("TableView vinculada à lista: " + (tabelaTurmas.getItems() == turmas));
        System.out.println("TableView visível: " + tabelaTurmas.isVisible());
        System.out.println("TableView gerenciada: " + tabelaTurmas.isManaged());
        System.out.println("Altura da TableView: " + tabelaTurmas.getHeight());
        System.out.println("Largura da TableView: " + tabelaTurmas.getWidth());

        // Verifica se há dados para mostrar
        if (!turmas.isEmpty()) {
            System.out.println("Primeira turma na lista: " + turmas.get(0).getSemestre());
        }
        System.out.println("======================================\n");
    }

    // Método para teste
    private void testeSalvamentoImediato() {
        System.out.println("\n🧪 INICIANDO TESTE DE SALVAMENTO IMEDIATO");

        // Cria uma turma de teste
        Turma turmaTeste = new Turma();
        turmaTeste.setSemestre("2024.1-TESTE");
        turmaTeste.setHorario("Segunda 10:00-12:00");

        // Tenta pegar a primeira disciplina e professor disponíveis
        if (!disciplinas.isEmpty() && !professores.isEmpty()) {
            turmaTeste.setDisciplina(disciplinas.get(0));
            turmaTeste.setProfessor(professores.get(0));

            System.out.println("📝 Turma teste criada:");
            System.out.println("   - Semestre: " + turmaTeste.getSemestre());
            System.out.println("   - Horário: " + turmaTeste.getHorario());
            System.out.println("   - Disciplina: " + turmaTeste.getDisciplina().getNome());
            System.out.println("   - Professor: " + turmaTeste.getProfessor().getNome());

            // Adiciona diretamente na lista (sem salvar no banco)
            turmas.add(turmaTeste);
            System.out.println("✅ Turma teste adicionada na ObservableList");
            System.out.println("📊 Tamanho da lista agora: " + turmas.size());

            // Força refresh da tabela
            tabelaTurmas.refresh();
            System.out.println("🔄 Tabela atualizada");
        } else {
            System.out.println("❌ Não há disciplinas ou professores para teste");
        }
    }

    // Método auxiliar para debug.
    public void imprimirEstadoAtual() {
        System.out.println("\n=== ESTADO ATUAL DO TURMA CONTROLLER ===");
        System.out.println("Turmas na ObservableList: " + turmas.size());
        System.out.println("Disciplinas carregadas: " + disciplinas.size());
        System.out.println("Professores carregados: " + professores.size());
        System.out.println("Turma em edição: " + (turmaEmEdicao != null ? turmaEmEdicao.getSemestre() : "Nenhuma"));
        System.out.println("Colunas na tabela: " + tabelaTurmas.getColumns().size());
        System.out.println("Items na tabela: " + tabelaTurmas.getItems().size());
        System.out.println("========================================\n");
    }
}