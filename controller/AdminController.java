package controller;

import Dao.QuadraDAO;
import Dao.ReservaDAO;
import Dao.UsuarioDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import model.Quadra;
import model.Reserva;
import model.Usuario;
import util.SessaoUsuario;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class AdminController {

    @FXML
    private TableView<Usuario> tabelaClientes;
    @FXML private TableView<Quadra> tabelaQuadras;
    @FXML private TableView<Reserva> tabelaReservas;
    @FXML private BorderPane rootPane;
    @FXML private TextField txtNomeQuadra;
    @FXML private ComboBox<Quadra.TipoQuadra> comboTipoQuadra;
    @FXML private TextField txtValorHora;
    @FXML private TextArea txtDescricaoQuadra;
    @FXML private DatePicker dateRelatorioInicio;
    @FXML private DatePicker dateRelatorioFim;
    @FXML private Button btnSair;

    private UsuarioDAO usuarioDAO;
    private QuadraDAO quadraDAO;
    private ReservaDAO reservaDAO;

    public AdminController() {
        this.usuarioDAO = new UsuarioDAO();
        this.quadraDAO = new QuadraDAO();
        this.reservaDAO = new ReservaDAO();
    }

    @FXML
    private void initialize() {
        configurarTabelas();
        carregarDados();
        comboTipoQuadra.setItems(FXCollections.observableArrayList(Quadra.TipoQuadra.values()));
    }

    @FXML
    private void cadastrarQuadra() {
        try {
            if (txtNomeQuadra.getText().trim().isEmpty() ||
                    comboTipoQuadra.getValue() == null ||
                    txtValorHora.getText().trim().isEmpty()) {
                mostrarMensagem("Erro", "Preencha todos os campos obrigatórios!", Alert.AlertType.ERROR);
                return;
            }
            double valorHora;
            try {
                valorHora = Double.parseDouble(txtValorHora.getText().trim());
                if (valorHora <= 0) {
                    mostrarMensagem("Erro", "Valor por hora deve ser maior que zero!", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarMensagem("Erro", "Valor por hora deve ser um número válido!", Alert.AlertType.ERROR);
                return;
            }
            Quadra novaQuadra = new Quadra();
            novaQuadra.setNome(txtNomeQuadra.getText().trim());
            novaQuadra.setTipo(comboTipoQuadra.getValue());
            novaQuadra.setValorHora(valorHora);
            novaQuadra.setDescricao(txtDescricaoQuadra.getText().trim());
            novaQuadra.setDisponivel(true);

            quadraDAO.salvar(novaQuadra);

            limparCamposQuadra();
            mostrarMensagem("Sucesso", "Quadra cadastrada com sucesso!", Alert.AlertType.INFORMATION);

            carregarDados();

        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro ao cadastrar quadra: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void limparCamposQuadra() {
        txtNomeQuadra.clear();
        comboTipoQuadra.setValue(null);
        txtValorHora.clear();
        txtDescricaoQuadra.clear();
    }

    @FXML
    private void excluirCliente() {
        Usuario cliente = tabelaClientes.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            mostrarMensagem("Aviso", "Selecione um cliente!", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmação");
        confirmacao.setContentText("Excluir este cliente?");
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.OK) {
                try {
                    usuarioDAO.excluir(cliente.getId());
                    carregarDados();
                    mostrarMensagem("Sucesso", "Cliente excluído!", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    mostrarMensagem("Erro", "Erro ao excluir!", Alert.AlertType.ERROR);
                }
            }
        });
    }

    @FXML
    private void excluirReserva() {
        Reserva reserva = tabelaReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) {
            mostrarMensagem("Aviso", "Selecione uma reserva!", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmação");
        confirmacao.setContentText("Excluir esta reserva?");

        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.OK) {
                try {
                    reservaDAO.excluir(reserva.getId());
                    carregarDados();
                    mostrarMensagem("Sucesso", "Reserva excluída!", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    mostrarMensagem("Erro", "Erro ao excluir!", Alert.AlertType.ERROR);
                }
            }
        });
    }

    @FXML
    private void excluirQuadra() {
        Quadra quadra = tabelaQuadras.getSelectionModel().getSelectedItem();
        if (quadra == null) {
            mostrarMensagem("Aviso", "Selecione uma quadra!", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmação");
        confirmacao.setContentText("Excluir esta quadra?");

        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.OK) {
                try {
                    quadraDAO.excluir(quadra.getId());
                    carregarDados();
                    mostrarMensagem("Sucesso", "Quadra excluída!", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    mostrarMensagem("Erro", "Erro ao excluir!", Alert.AlertType.ERROR);
                }
            }
        });
    }

    @FXML
    private void sair() {
        try {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Confirmar Saída");
            confirmacao.setHeaderText("Deseja sair?");
            confirmacao.setContentText("Você será redirecionado para a tela de login.");

            if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                SessaoUsuario.getInstance().logout();
                Parent loginRoot = FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"));
                Stage currentStage = (Stage) rootPane.getScene().getWindow();

                Scene loginScene = new Scene(loginRoot);
                currentStage.setScene(loginScene);
                currentStage.setTitle("Play Spot - Login");
                currentStage.setMaximized(true);
                currentStage.show();
            }

        } catch (Exception e) {
            System.out.println("Erro ao sair: " + e.getMessage());
            e.printStackTrace();
            mostrarMensagem("Erro", "Erro ao sair do sistema!", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void dashboard() {
        TabPane tabPane = (TabPane) rootPane.getScene().lookup("#tabPaneAdmin");
        if (tabPane != null) tabPane.getSelectionModel().select(0);
    }

    @FXML
    private void clientes() {
        TabPane tabPane = (TabPane) rootPane.getScene().lookup("#tabPaneAdmin");
        if (tabPane != null) {
            tabPane.getSelectionModel().select(1);
            carregarDados();
        }
    }

    @FXML
    private void quadras() {
        TabPane tabPane = (TabPane) rootPane.getScene().lookup("#tabPaneAdmin");
        if (tabPane != null) {
            tabPane.getSelectionModel().select(2);
            carregarDados();
        }
    }

    @FXML
    private void reservas() {
        TabPane tabPane = (TabPane) rootPane.getScene().lookup("#tabPaneAdmin");
        if (tabPane != null) {
            tabPane.getSelectionModel().select(3);
            carregarDados();
        }
    }

    @FXML
    private void relatorios() {
        TabPane tabPane = (TabPane) rootPane.getScene().lookup("#tabPaneAdmin");
        if (tabPane != null) tabPane.getSelectionModel().select(4);
    }

    private void configurarTabelas() {
        try {
            TableColumn<Usuario, Integer> colClienteId = (TableColumn<Usuario, Integer>) tabelaClientes.getColumns().get(0);
            TableColumn<Usuario, String> colClienteNome = (TableColumn<Usuario, String>) tabelaClientes.getColumns().get(1);
            TableColumn<Usuario, String> colClienteEmail = (TableColumn<Usuario, String>) tabelaClientes.getColumns().get(2);
            TableColumn<Usuario, String> colClienteTelefone = (TableColumn<Usuario, String>) tabelaClientes.getColumns().get(3);

            colClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colClienteNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
            colClienteEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
            colClienteTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));

            TableColumn<Quadra, Integer> colQuadraId = (TableColumn<Quadra, Integer>) tabelaQuadras.getColumns().get(0);
            TableColumn<Quadra, String> colQuadraNome = (TableColumn<Quadra, String>) tabelaQuadras.getColumns().get(1);
            TableColumn<Quadra, String> colQuadraTipo = (TableColumn<Quadra, String>) tabelaQuadras.getColumns().get(2);
            TableColumn<Quadra, Double> colQuadraValor = (TableColumn<Quadra, Double>) tabelaQuadras.getColumns().get(3);

            colQuadraId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colQuadraNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
            colQuadraTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
            colQuadraValor.setCellValueFactory(new PropertyValueFactory<>("valorHora"));

            TableColumn<Reserva, Integer> colReservaId = (TableColumn<Reserva, Integer>) tabelaReservas.getColumns().get(0);
            TableColumn<Reserva, String> colReservaCliente = (TableColumn<Reserva, String>) tabelaReservas.getColumns().get(1);
            TableColumn<Reserva, String> colReservaQuadra = (TableColumn<Reserva, String>) tabelaReservas.getColumns().get(2);
            TableColumn<Reserva, LocalDate> colReservaData = (TableColumn<Reserva, LocalDate>) tabelaReservas.getColumns().get(3);
            TableColumn<Reserva, String> colReservaHorario = (TableColumn<Reserva, String>) tabelaReservas.getColumns().get(4);
            TableColumn<Reserva, Double> colReservaValor = (TableColumn<Reserva, Double>) tabelaReservas.getColumns().get(5);

            colReservaId.setCellValueFactory(new PropertyValueFactory<>("id"));

            colReservaCliente.setCellValueFactory(cellData -> {
                Reserva reserva = cellData.getValue();
                return new SimpleStringProperty(reserva.getCliente() != null ? reserva.getCliente().getNome() : "N/A");
            });

            colReservaQuadra.setCellValueFactory(cellData -> {
                Reserva reserva = cellData.getValue();
                return new SimpleStringProperty(reserva.getQuadra() != null ? reserva.getQuadra().getNome() : "N/A");
            });

            colReservaData.setCellValueFactory(new PropertyValueFactory<>("dataReserva"));

            colReservaHorario.setCellValueFactory(cellData -> {
                Reserva reserva = cellData.getValue();
                if (reserva.getHoraInicio() != null && reserva.getHoraFim() != null) {
                    return new SimpleStringProperty(reserva.getHoraInicio() + " - " + reserva.getHoraFim());
                }
                return new SimpleStringProperty("N/A");
            });

            colReservaValor.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
            System.out.println("Tabelas configuradas com sucesso!");

        } catch (Exception e) {
            System.out.println("Erro ao configurar tabelas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void carregarDados() {
        try {
            List<Usuario> clientes = usuarioDAO.listarTodos();
            tabelaClientes.setItems(FXCollections.observableArrayList(clientes));
            List<Quadra> quadras = quadraDAO.listarTodos();
            tabelaQuadras.setItems(FXCollections.observableArrayList(quadras));
            List<Reserva> reservas = reservaDAO.listarTodos();
            tabelaReservas.setItems(FXCollections.observableArrayList(reservas));

        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro ao carregar dados!", Alert.AlertType.ERROR);
        }
    }

    private void carregarDadosRelatorios() {
        try {
            if (dateRelatorioInicio.getValue() != null && dateRelatorioFim.getValue() != null) {
                LocalDate dataInicio = dateRelatorioInicio.getValue();
                LocalDate dataFim = dateRelatorioFim.getValue();

                if (dataInicio.isAfter(dataFim)) {
                    mostrarMensagem("Erro", "Data início não pode ser após data fim!", Alert.AlertType.ERROR);
                    return;
                }

                mostrarMensagem("Relatório",
                        "Relatório gerado para o período:\n" +
                                "De: " + dataInicio + "\n" +
                                "Até: " + dataFim + "\n\n" +
                                "Funcionalidade em desenvolvimento...",
                        Alert.AlertType.INFORMATION);
            }
        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro ao gerar relatório: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void gerarRelatorio() {
        try {
            if (dateRelatorioInicio.getValue() == null || dateRelatorioFim.getValue() == null) {
                mostrarMensagem("Aviso", "Selecione as datas de início e fim para gerar o relatório!", Alert.AlertType.WARNING);
                return;
            }
            LocalDate dataInicio = dateRelatorioInicio.getValue();
            LocalDate dataFim = dateRelatorioFim.getValue();

            if (dataInicio.isAfter(dataFim)) {
                mostrarMensagem("Erro", "Data início não pode ser após data fim!", Alert.AlertType.ERROR);
                return;
            }

            gerarRelatorioCompleto(dataInicio, dataFim);

        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro ao gerar relatório: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void gerarRelatorioCompleto(LocalDate dataInicio, LocalDate dataFim) {
        try {
            int totalReservas = reservaDAO.contarReservasPorPeriodo(dataInicio, dataFim);

            double faturamentoTotal = calcularFaturamentoPeriodo(dataInicio, dataFim);
            List<Object[]> quadrasMaisUtilizadas = reservaDAO.obterQuadrasMaisUtilizadas();

            StringBuilder relatorio = new StringBuilder();
            relatorio.append("   RELATÓRIO PLAY SPOT    \n\n");
            relatorio.append("Período: ").append(dataInicio).append(" a ").append(dataFim).append("\n");
            relatorio.append("Data de geração: ").append(LocalDate.now()).append("\n\n");

            relatorio.append("    RESUMO    \n");
            relatorio.append("Total de reservas: ").append(totalReservas).append("\n");
            relatorio.append("Faturamento total: R$ ").append(String.format("%.2f", faturamentoTotal)).append("\n\n");

            relatorio.append("    QUADRAS MAIS UTILIZADAS    \n");
            if (quadrasMaisUtilizadas.isEmpty()) {
                relatorio.append("Nenhuma reserva no período.\n");
            } else {
                for (Object[] quadra : quadrasMaisUtilizadas) {
                    relatorio.append("- ").append(quadra[0]).append(": ").append(quadra[1]).append(" reservas\n");
                }
            }

            relatorio.append("\n    DETALHES ADICIONAIS    \n");
            relatorio.append("Total de clientes: ").append(usuarioDAO.listarTodos().size()).append("\n");
            relatorio.append("Total de quadras: ").append(quadraDAO.listarTodos().size()).append("\n");

            TextArea textArea = new TextArea(relatorio.toString());
            textArea.setEditable(false);
            textArea.setWrapText(true);
            textArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12;");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Relatório Gerencial");
            alert.setHeaderText("Relatório Gerado com Sucesso");
            alert.getDialogPane().setContent(textArea);
            alert.getDialogPane().setPrefSize(600, 400);
            alert.showAndWait();

        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro ao gerar relatório completo: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private double calcularFaturamentoPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        try {
            List<Reserva> reservasPeriodo = reservaDAO.listarTodos().stream()
                    .filter(reserva -> !reserva.getDataReserva().isBefore(dataInicio) &&
                            !reserva.getDataReserva().isAfter(dataFim) &&
                            reserva.getStatus() == Reserva.StatusReserva.CONFIRMADA)
                    .collect(Collectors.toList());

            return reservasPeriodo.stream()
                    .mapToDouble(Reserva::getValorTotal)
                    .sum();

        } catch (Exception e) {
            System.out.println("Erro ao calcular faturamento: " + e.getMessage());
            return 0.0;
        }
    }

    private void mostrarMensagem(String titulo, String mensagem, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}