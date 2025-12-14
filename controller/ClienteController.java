package controller;

import Dao.UsuarioDAO;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import model.Reserva;
import model.Quadra;
import Dao.ReservaDAO;
import Dao.QuadraDAO;
import model.Usuario;
import javafx.beans.property.SimpleStringProperty;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class ClienteController implements Initializable {

    @FXML private TabPane tabPanePrincipal;
    @FXML private Tab tabInicio;
    @FXML private Tab tabMinhasReservas;
    @FXML private Tab tabNovaReserva;
    @FXML private Tab tabMeuPerfil;
    @FXML private Label labelUsuario;
    @FXML private TableView<Reserva> tabelaReservas;
    @FXML private Button btnCancelarReserva;
    @FXML private Button btnDetalhesReserva;
    @FXML private ComboBox<Quadra> comboQuadras;
    @FXML private DatePicker datePickerReserva;
    @FXML private ComboBox<String> comboHoraInicio;
    @FXML private ComboBox<String> comboHoraFim;
    @FXML private Label labelResumoQuadra;
    @FXML private Label labelResumoData;
    @FXML private Label labelResumoHorario;
    @FXML private Label labelResumoDuracao;
    @FXML private Label labelResumoValor;
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtCPF;
    @FXML private PasswordField pfNovaSenha;
    @FXML private PasswordField pfConfirmarSenha;

    private Usuario usuario;
    private int usuarioId;
    private ReservaDAO reservaDAO;
    private QuadraDAO quadraDAO;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        reservaDAO = new ReservaDAO();
        quadraDAO = new QuadraDAO();
        configurarComponentes();
        configurarTabelaReservas();
        configurarTooltips();
        carregarQuadras();
    }

    private void configurarComponentes() {
        List<String> todosHorarios = Arrays.asList(
                "08:00", "09:00", "10:00", "11:00",
                "12:00","13:00",
                "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
        );
        comboHoraInicio.getItems().setAll(todosHorarios);
        comboHoraFim.getItems().setAll(todosHorarios);
        datePickerReserva.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        comboQuadras.valueProperty().addListener((obs, oldVal, newVal) -> {
            atualizarResumo();
            if (newVal != null && datePickerReserva.getValue() != null) {
                atualizarTodosHorariosDisponiveis();
            }
        });

        datePickerReserva.valueProperty().addListener((obs, oldVal, newVal) -> {
            atualizarResumo();
            if (newVal != null && comboQuadras.getValue() != null) {
                atualizarTodosHorariosDisponiveis();
            }
        });

        comboHoraInicio.valueProperty().addListener((obs, oldVal, newVal) -> {
            atualizarResumo();
            atualizarHorariosFim();
        });
        comboHoraFim.valueProperty().addListener((obs, oldVal, newVal) -> atualizarResumo());
    }

    private void atualizarTodosHorariosDisponiveis() {
        Quadra quadra = comboQuadras.getValue();
        LocalDate data = datePickerReserva.getValue();

        if (quadra == null || data == null) {
            comboHoraInicio.getItems().setAll(Arrays.asList(
                    "08:00", "09:00", "10:00", "11:00",
                    "12:00","13:00",
                    "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
            ));
            return;
        }
        List<LocalTime> horariosOcupados = getHorariosOcupados(quadra.getId(), data);
        List<String> horariosDisponiveisInicio = new ArrayList<>();

        for (String horario : Arrays.asList("08:00", "09:00", "10:00", "11:00",
                "12:00","13:00","14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00")) {
            LocalTime horarioAtual = LocalTime.parse(horario + ":00");
            if (!horariosOcupados.contains(horarioAtual)) {
                horariosDisponiveisInicio.add(horario);
            }
        }
        comboHoraInicio.getItems().setAll(horariosDisponiveisInicio);
        atualizarHorariosFim();
    }

    private void atualizarHorariosFim() {
        String horaInicio = comboHoraInicio.getValue();
        Quadra quadra = comboQuadras.getValue();
        LocalDate data = datePickerReserva.getValue();

        if (horaInicio == null || quadra == null || data == null) {
            comboHoraFim.getItems().setAll(Arrays.asList(
                    "08:00", "09:00", "10:00", "11:00",
                    "12:00","13:00",
                    "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
            ));
            return;
        }
        List<LocalTime> horariosOcupados = getHorariosOcupados(quadra.getId(), data);
        List<String> horariosDisponiveis = new ArrayList<>();
        LocalTime inicio = LocalTime.parse(horaInicio + ":00");

        for (String horario : Arrays.asList("08:00", "09:00", "10:00", "11:00",
                "12:00","13:00",
                "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00")) {

            LocalTime horarioAtual = LocalTime.parse(horario + ":00");

            if (horarioAtual.isAfter(inicio) && !horariosOcupados.contains(horarioAtual)) {
                horariosDisponiveis.add(horario);
            }
        }

        comboHoraFim.getItems().setAll(horariosDisponiveis);
        String horaFimAtual = comboHoraFim.getValue();
        if (horaFimAtual != null) {
            LocalTime fimAtual = LocalTime.parse(horaFimAtual + ":00");
            if (!fimAtual.isAfter(inicio) || horariosOcupados.contains(fimAtual)) {
                comboHoraFim.setValue(null);
            }
        }
    }
    private void carregarQuadras() {
        try {
            List<Quadra> quadras = quadraDAO.listarDisponiveis();
            comboQuadras.getItems().setAll(quadras);
            System.out.println("Quadras: " + quadras.size());
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Erro", "Erro ao carregar quadras: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    @FXML
    private void irParaInicio() {
        tabPanePrincipal.getSelectionModel().select(tabInicio);
        System.out.println("Navegando Início");
    }

    @FXML
    private void irParaMinhasReservas() {
        tabPanePrincipal.getSelectionModel().select(tabMinhasReservas);
        System.out.println("Navegando Minhas Reservas");
        atualizarMinhasReservas();
    }

    @FXML
    private void irParaNovaReserva() {
        tabPanePrincipal.getSelectionModel().select(tabNovaReserva);
        System.out.println("Navegando Nova Reserva");
        limparFormularioReserva();
    }

    @FXML
    private void irParaMeuPerfil() {
        tabPanePrincipal.getSelectionModel().select(tabMeuPerfil);
        System.out.println("Navegando Meu Perfil");
        if (usuario == null) {
            System.out.println("usuário é null, recarregando a sessão");
            usuario = util.SessaoUsuario.getInstance().getUsuarioLogado();
        }
        carregarDadosPerfil();
    }

    @FXML
    private void sair() {
        try {
            util.SessaoUsuario.getInstance().logout();

            Parent loginRoot = FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"));
            Stage loginStage = new Stage();
            Scene loginScene = new Scene(loginRoot);
            loginStage.setScene(loginScene);
            loginStage.setTitle("Play Spot - Login");
            loginStage.setMaximized(true);
            loginStage.setFullScreen(true);
            loginStage.setFullScreenExitHint("Pressione ESC para sair do modo tela cheia");
            loginStage.setFullScreenExitKeyCombination(KeyCombination.keyCombination("ESC"));
            Stage currentStage = (Stage) tabPanePrincipal.getScene().getWindow();
            currentStage.close();
            loginStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            Platform.exit();
        }
    }


    @FXML
    private void atualizarMinhasReservas() {
        try {
            System.out.println("Buscando reservas para usuário ID: " + usuarioId);

            if (usuarioId == 0 && usuario != null) {
                usuarioId = usuario.getId();
                System.out.println("Usuario ID obtido: " + usuarioId);
            }

            List<Reserva> reservas = reservaDAO.buscarPorCliente(usuarioId);
            System.out.println("Reservas encontradas: " + reservas.size());

            tabelaReservas.getItems().setAll(reservas);
            tabelaReservas.refresh();

            System.out.println("Tabela atualizada com " + reservas.size() + " reservas");

        } catch (Exception e) {
            System.out.println("erro carregar reservas: " + e.getMessage());
            if (tabelaReservas != null) {
                tabelaReservas.getItems().clear();
            }
            mostrarAlerta("Aviso", "Nenhuma reserva encontrada ou erro ao carregar.", Alert.AlertType.INFORMATION);
        }
    }

    private void configurarTabelaReservas() {
        try {
            TableColumn<Reserva, Integer> colId = (TableColumn<Reserva, Integer>) tabelaReservas.getColumns().get(0);
            TableColumn<Reserva, String> colQuadra = (TableColumn<Reserva, String>) tabelaReservas.getColumns().get(1);
            TableColumn<Reserva, LocalDate> colData = (TableColumn<Reserva, LocalDate>) tabelaReservas.getColumns().get(2);
            TableColumn<Reserva, String> colHorario = (TableColumn<Reserva, String>) tabelaReservas.getColumns().get(3);
            TableColumn<Reserva, String> colStatus = (TableColumn<Reserva, String>) tabelaReservas.getColumns().get(4);
            TableColumn<Reserva, Double> colValor = (TableColumn<Reserva, Double>) tabelaReservas.getColumns().get(5);

            colId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colQuadra.setCellValueFactory(cellData -> {
                Reserva reserva = cellData.getValue();
                return new SimpleStringProperty(reserva.getQuadra() != null ? reserva.getQuadra().getNome() : "N/A");
            });
            colData.setCellValueFactory(new PropertyValueFactory<>("dataReserva"));
            colHorario.setCellValueFactory(cellData -> {
                Reserva reserva = cellData.getValue();
                if (reserva.getHoraInicio() != null && reserva.getHoraFim() != null) {
                    return new SimpleStringProperty(reserva.getHoraInicio() + " - " + reserva.getHoraFim());
                }
                return new SimpleStringProperty("N/A");
            });
            colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
            colValor.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));

            tabelaReservas.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldSelection, newSelection) -> {
                        boolean itemSelecionado = newSelection != null;
                        btnCancelarReserva.setDisable(!itemSelecionado);
                        btnDetalhesReserva.setDisable(!itemSelecionado);
                    }
            );

        } catch (Exception e) {
            System.out.println("Erro ao configurar reservas: " + e.getMessage());
        }
    }

    @FXML
    private void verDetalhesReserva() {
        Reserva reserva = tabelaReservas.getSelectionModel().getSelectedItem();
        if (reserva != null) {
            String detalhes = "Quadra: " + reserva.getQuadra().getNome() + "\n" +
                    "Data: " + reserva.getDataReserva() + "\n" +
                    "Horário: " + reserva.getHoraInicio() + " - " + reserva.getHoraFim() + "\n" +
                    "Status: " + reserva.getStatus() + "\n" +
                    "Valor: R$ " + reserva.getValorTotal();

            mostrarAlerta("Detalhes da Reserva", detalhes, Alert.AlertType.INFORMATION);
        }
    }
    private void atualizarResumo() {
        Quadra quadra = comboQuadras.getValue();
        LocalDate data = datePickerReserva.getValue();
        String horaInicio = comboHoraInicio.getValue();
        String horaFim = comboHoraFim.getValue();

        if (quadra != null) {
            labelResumoQuadra.setText(quadra.getNome());
        } else {
            labelResumoQuadra.setText("-");
        }

        if (data != null) {
            labelResumoData.setText(data.toString());
        } else {
            labelResumoData.setText("-");
        }
        if (horaInicio != null && horaFim != null) {
            labelResumoHorario.setText(horaInicio + " - " + horaFim);

            LocalTime inicio = LocalTime.parse(horaInicio + ":00");
            LocalTime fim = LocalTime.parse(horaFim + ":00");
            long duracaoHoras = java.time.Duration.between(inicio, fim).toHours();
            labelResumoDuracao.setText(duracaoHoras + " hora(s)");

            if (quadra != null) {
                double valorTotal = quadra.getValorHora() * duracaoHoras;
                labelResumoValor.setText("R$ " + valorTotal);
            }
        } else {
            labelResumoHorario.setText("-");
            labelResumoDuracao.setText("-");
            if (quadra != null) {
                labelResumoValor.setText("R$ " + quadra.getValorHora() + " (1h)");
            } else {
                labelResumoValor.setText("R$ 0,00");
            }
        }
    }

    @FXML
    private void fazerReserva() {
        if (!validarFormularioReserva()) {
            return;
        }

        try {
            Quadra quadra = comboQuadras.getValue();
            LocalDate data = datePickerReserva.getValue();
            String horaInicio = comboHoraInicio.getValue();
            String horaFim = comboHoraFim.getValue();

            LocalTime inicio = LocalTime.parse(horaInicio + ":00");
            LocalTime fim = LocalTime.parse(horaFim + ":00");
            long duracaoHoras = java.time.Duration.between(inicio, fim).toHours();
            double valorTotal = quadra.getValorHora() * duracaoHoras;

            boolean conflito = reservaDAO.verificarConflitoHorario(
                    quadra.getId(),
                    data,
                    inicio,
                    fim,
                    0
            );

            if (conflito) {
                mostrarAlerta("Conflito de Horário",
                        "Já existe uma reserva para esta quadra no horário selecionado!\n" + "Por favor, escolha outro horário ou outra quadra.",
                        Alert.AlertType.WARNING);
                return;
            }

            Reserva novaReserva = new Reserva();
            novaReserva.setCliente(usuario);
            novaReserva.setQuadra(quadra);
            novaReserva.setDataReserva(data);
            novaReserva.setHoraInicio(inicio);
            novaReserva.setHoraFim(fim);
            novaReserva.setValorTotal(valorTotal);
            novaReserva.setStatus(Reserva.StatusReserva.CONFIRMADA);

            reservaDAO.salvar(novaReserva);

            mostrarAlerta("Sucesso", "Reserva criada com sucesso!\n" + "Quadra: " + quadra.getNome() + "\n" + "Data: " + data + "\n" + "Horário: " + horaInicio + " - " + horaFim + "\n" + "Duração: " + duracaoHoras + " hora(s)\n" + "Valor: R$ " + valorTotal,
                    Alert.AlertType.INFORMATION);

            limparFormularioReserva();
            irParaMinhasReservas();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Erro", "Erro ao fazer reserva: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelarReserva() {
        Reserva reserva = tabelaReservas.getSelectionModel().getSelectedItem();
        if (reserva != null) {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Confirmar Cancelamento");
            confirmacao.setHeaderText("Deseja cancelar a reserva?");
            confirmacao.setContentText("ID: " + reserva.getId() + "\nStatus: " + reserva.getStatus());

            if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    reservaDAO.cancelarReserva(reserva.getId());
                    mostrarAlerta("Sucesso", "Reserva cancelada com sucesso!", Alert.AlertType.INFORMATION);
                    atualizarMinhasReservas();
                } catch (Exception e) {
                    mostrarAlerta("Erro", "Erro ao cancelar reserva: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        }
    }

    private boolean validarFormularioReserva() {
        if (comboQuadras.getValue() == null) {
            mostrarAlerta("Erro", "Selecione uma quadra", Alert.AlertType.ERROR);
            return false;
        }
        if (datePickerReserva.getValue() == null) {
            mostrarAlerta("Erro", "Selecione a data", Alert.AlertType.ERROR);
            return false;
        }
        if (comboHoraInicio.getValue() == null) {
            mostrarAlerta("Erro", "Selecione a hora de início", Alert.AlertType.ERROR);
            return false;
        }
        if (comboHoraFim.getValue() == null) {
            mostrarAlerta("Erro", "Selecione a hora de fim", Alert.AlertType.ERROR);
            return false;
        }

        if (datePickerReserva.getValue().isBefore(LocalDate.now())) {
            mostrarAlerta("Erro", "Não é possível reservar para datas passadas!", Alert.AlertType.ERROR);
            return false;
        }

        String horaInicio = comboHoraInicio.getValue();
        String horaFim = comboHoraFim.getValue();
        LocalTime inicio = LocalTime.parse(horaInicio + ":00");
        LocalTime fim = LocalTime.parse(horaFim + ":00");

        if (!fim.isAfter(inicio)) {
            mostrarAlerta("Erro", "A hora de fim deve ser depois da hora de início", Alert.AlertType.ERROR);
            return false;
        }

        long duracaoMinutos = java.time.Duration.between(inicio, fim).toMinutes();
        if (duracaoMinutos < 60) {
            mostrarAlerta("Erro", "A reserva deve ter no mínimo 1 hora de duração", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private List<LocalTime> getHorariosOcupados(int idQuadra, LocalDate data) {
        List<LocalTime> horariosOcupados = new ArrayList<>();

        try {
            List<Reserva> reservasDoDia = reservaDAO.buscarPorData(data);

            for (Reserva reserva : reservasDoDia) {
                if (reserva.getQuadra().getId() == idQuadra &&
                        reserva.getStatus() == Reserva.StatusReserva.CONFIRMADA) {

                    LocalTime inicio = reserva.getHoraInicio();
                    LocalTime fim = reserva.getHoraFim();

                    System.out.println("Reserva encontrada: " + inicio + " - " + fim);

                    LocalTime hora = inicio;
                    while (hora.isBefore(fim)) {
                        horariosOcupados.add(hora);
                        System.out.println("Horário ocupado: " + hora);
                        hora = hora.plusHours(1);
                    }
                }
            }

            System.out.println("Total de horários ocupados: " + horariosOcupados);

        } catch (Exception e) {
            System.out.println("Erro ao buscar horários ocupados: " + e.getMessage());
        }

        return horariosOcupados;
    }

    private void configurarTooltips() {
        Tooltip tooltip = new Tooltip();
        comboHoraInicio.setTooltip(tooltip);

        comboQuadras.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && datePickerReserva.getValue() != null) {
                List<LocalTime> ocupados = getHorariosOcupados(newVal.getId(), datePickerReserva.getValue());
                if (!ocupados.isEmpty()) {
                    String horariosOcupadosStr = ocupados.stream()
                            .map(t -> t.toString().substring(0, 5))
                            .collect(Collectors.joining(", "));
                    tooltip.setText("Horários ocupados: " + horariosOcupadosStr);
                } else {
                    tooltip.setText("Todos horários disponíveis");
                }
            }
        });

        datePickerReserva.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && comboQuadras.getValue() != null) {
                List<LocalTime> ocupados = getHorariosOcupados(comboQuadras.getValue().getId(), newVal);
                if (!ocupados.isEmpty()) {
                    String horariosOcupadosStr = ocupados.stream()
                            .map(t -> t.toString().substring(0, 5))
                            .collect(Collectors.joining(", "));
                    tooltip.setText("Horários ocupados: " + horariosOcupadosStr);
                } else {
                    tooltip.setText("Todos horários disponíveis");
                }
            }
        });
    }

    private void limparFormularioReserva() {
        comboQuadras.setValue(null);
        datePickerReserva.setValue(null);
        comboHoraInicio.setValue(null);
        comboHoraFim.setValue(null);
        List<String> todosHorarios = Arrays.asList(
                "08:00", "09:00", "10:00", "11:00",
                "12:00","13:00","14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
        );
        comboHoraInicio.getItems().setAll(todosHorarios);
        comboHoraFim.getItems().setAll(todosHorarios);

        labelResumoQuadra.setText("-");
        labelResumoData.setText("-");
        labelResumoHorario.setText("-");
        labelResumoDuracao.setText("-");
        labelResumoValor.setText("R$ 0,00");
    }


    private void carregarDadosPerfil() {
        try {
            if (usuario != null) {
                txtNome.setText(usuario.getNome());
                txtEmail.setText(usuario.getEmail());
                txtTelefone.setText(usuario.getTelefone() != null ? usuario.getTelefone() : "");
                txtCPF.setText(usuario.getCpf() != null ? usuario.getCpf() : "");
                limparCamposSenha();
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar dados do perfil: " + e.getMessage());
        }
    }

    @FXML
    private void salvarPerfil() {
        if (!validarDadosPessoais()) {
            return;
        }
        try {
            usuario.setNome(txtNome.getText().trim());
            usuario.setEmail(txtEmail.getText().trim());
            usuario.setTelefone(txtTelefone.getText().trim());
            usuario.setCpf(txtCPF.getText().trim());
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            usuarioDAO.atualizar(usuario);

            mostrarAlerta("Sucesso", "Perfil atualizado com sucesso!", Alert.AlertType.INFORMATION);

            if (labelUsuario != null) {
                labelUsuario.setText("Bem-vindo ao Play Spot, " + usuario.getNome());
            }

        } catch (Exception e) {
            mostrarAlerta("Erro", "Erro ao atualizar perfil: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void alterarSenha() {
        if (usuario == null) {
            System.out.println("ERRO CRÍTICO: usuário é null no alterarSenha()");
            mostrarAlerta("Erro", "Sessão expirada. Faça login novamente.", Alert.AlertType.ERROR);
            return;
        }

        if (!validarFormularioSenha()) {
            return;
        }

        try {
            System.out.println("Alterando senha para usuário: " + usuario.getNome() + " (ID: " + usuario.getId() + ")");
            usuario.setSenha(pfNovaSenha.getText());
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            usuarioDAO.atualizar(usuario);;
            mostrarAlerta("Sucesso", "Senha alterada com sucesso!", Alert.AlertType.INFORMATION);
            limparCamposSenha();

        } catch (Exception e) {
            System.out.println("ERRO ao alterar senha: " + e.getMessage());
            e.printStackTrace();
            mostrarAlerta("Erro", "Erro ao alterar senha: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void sairDaConta() {
        try {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Confirmar Saída");
            confirmacao.setHeaderText("Deseja sair da sua conta?");
            confirmacao.setContentText("Você será redirecionado para a tela de login.");

            if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                sair();
            }
        } catch (Exception e) {
            mostrarAlerta("Erro", "Erro ao sair da conta: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void alterarFotoPerfil() {
        mostrarAlerta("Info", "Funcionalidade de alterar foto em desenvolvimento", Alert.AlertType.INFORMATION);
    }

    private boolean validarDadosPessoais() {
        if (txtNome.getText().trim().isEmpty()) {
            mostrarAlerta("Erro", "Nome é obrigatório", Alert.AlertType.ERROR);
            return false;
        }

        if (txtEmail.getText().trim().isEmpty()) {
            mostrarAlerta("Erro", "Email é obrigatório", Alert.AlertType.ERROR);
            return false;
        }

        String email = txtEmail.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            mostrarAlerta("Erro", "Email inválido", Alert.AlertType.ERROR);
            return false;
        }

        String telefone = txtTelefone.getText().trim().replaceAll("[^0-9]", "");
        if (!telefone.isEmpty() && telefone.length() < 10) {
            mostrarAlerta("Erro", "Telefone deve ter pelo menos 10 dígitos", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private boolean validarFormularioSenha() {
        if (pfNovaSenha.getText().isEmpty()) {
            mostrarAlerta("Erro", "Nova senha é obrigatória", Alert.AlertType.ERROR);
            return false;
        }

        if (pfNovaSenha.getText().length() < 6) {
            mostrarAlerta("Erro", "Nova senha deve ter no mínimo 6 caracteres", Alert.AlertType.ERROR);
            return false;
        }

        if (!pfNovaSenha.getText().equals(pfConfirmarSenha.getText())) {
            mostrarAlerta("Erro", "As senhas não coincidem", Alert.AlertType.ERROR);
            return false;
        }
        return true;
    }

    private void limparCamposSenha() {
        pfNovaSenha.clear();
        pfConfirmarSenha.clear();
    }

    private void limparFormularioSenha() {
        pfNovaSenha.clear();
        pfConfirmarSenha.clear();
    }

    public void setUsuario(Usuario usuario) {
        if (usuario == null) {
            System.out.println("ERRO: Tentando setar usuário null!");
            return;
        }

        this.usuario = usuario;
        this.usuarioId = usuario.getId();

        System.out.println("Usuário setado: " + usuario.getNome() + " (ID: " + usuario.getId() + ")");

        if (labelUsuario != null) {
            labelUsuario.setText("Bem-vindo ao Play Spot, " + usuario.getNome());
        }
        carregarDadosPerfil();
        atualizarMinhasReservas();
    }

    private void mostrarAlerta(String titulo, String mensagem, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}