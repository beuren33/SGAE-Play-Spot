package controller;

import Dao.UsuarioDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import model.Usuario;
import util.SessaoUsuario;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;

public class LoginController {

    @FXML
    private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    private UsuarioDAO usuarioDAO;

    public LoginController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    @FXML
    private void entrar() {
        String email = txtEmail.getText().trim();
        String senha = txtSenha.getText().trim();

        if (email.isEmpty() || senha.isEmpty()) {
            mostrarMensagem("Erro", "Preencha todos os campos!", Alert.AlertType.ERROR);
            return;
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioDAO.buscarPorEmailSenha(email, senha);
            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();
                SessaoUsuario.getInstance().setUsuarioLogado(usuario);
                abrirTelaPrincipal(usuario);
            } else {
                mostrarMensagem("Erro", "Email ou senha inválidos!", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro de conexão!", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cadastrar() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/CadastroView.fxml"));
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.setFullScreen(true);
            stage.setTitle("Play Spot - Cadastro");
        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro ao carregar cadastro!", Alert.AlertType.ERROR);
        }
    }

    private void abrirTelaPrincipal(Usuario usuario) {
        try {
            String fxmlFile;
            String titulo;

            if ("ADMIN".equals(usuario.getTipo().name())) {
                fxmlFile = "/view/AdminView.fxml";
                titulo = "Play Spot - Administração";
                Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
                Stage stage = (Stage) txtEmail.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle(titulo);
                stage.setMaximized(true);
                stage.setFullScreen(true);
                stage.show();

            } else {
                fxmlFile = "/view/ClienteView.fxml";
                titulo = "Play Spot - Área do Cliente";

                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
                Parent root = loader.load();
                ClienteController clienteController = loader.getController();
                clienteController.setUsuario(usuario);
                Stage stage = (Stage) txtEmail.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle(titulo);
                stage.setMaximized(true);
                stage.setFullScreen(true);
                stage.show();
            }

        } catch (Exception e) {
            System.out.println("ERRO ao carregar tela: " + e.getMessage());
            e.printStackTrace();
            mostrarMensagem("Erro", "Erro ao carregar sistema!", Alert.AlertType.ERROR);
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