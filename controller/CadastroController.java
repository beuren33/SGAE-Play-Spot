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
import java.sql.SQLException;

public class CadastroController {

    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private PasswordField txtConfirmarSenha;

    private UsuarioDAO usuarioDAO;

    public CadastroController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    @FXML
    private void cadastrar() {
        if (!validarCampos()) return;

        if (usuarioDAO.emailExiste(txtEmail.getText().trim())) {
            mostrarMensagem("Erro", "Email já foi cadastrado!", Alert.AlertType.ERROR);
            return;
        }

        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(txtNome.getText().trim());
        novoUsuario.setCpf(txtCpf.getText().trim());
        novoUsuario.setTelefone(txtTelefone.getText().trim());
        novoUsuario.setEmail(txtEmail.getText().trim());
        novoUsuario.setSenha(txtSenha.getText().trim());
        novoUsuario.setTipo(Usuario.TipoUsuario.CLIENTE);

        usuarioDAO.salvar(novoUsuario);

        mostrarMensagem("Sucesso", "Cadastro foi realizado!", Alert.AlertType.INFORMATION);
        voltar();

    }

    @FXML
    private void voltar() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"));
            Stage loginStage = new Stage();
            Scene scene = new Scene(root);
            loginStage.setMaximized(true);
            loginStage.setFullScreen(true);
            loginStage.setScene(scene);
            loginStage.setTitle("Play Spot - Login");
            loginStage.setFullScreenExitHint("Pressione ESC para sair do modo tela cheia");
            loginStage.setFullScreenExitKeyCombination(KeyCombination.keyCombination("ESC"));
            Stage currentStage = (Stage) txtNome.getScene().getWindow();
            currentStage.close();
            loginStage.show();

        } catch (Exception e) {
            mostrarMensagem("Erro", "Erro ao voltar!", Alert.AlertType.ERROR);
        }
    }

    private boolean validarCampos() {
        return true;
    }

    private void mostrarMensagem(String titulo, String mensagem, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}