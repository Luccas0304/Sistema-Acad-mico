package utils;

import javafx.scene.control.Alert;

public class AlertaUtil {

    public static void mostrarAlerta(String titulo, String cabecalho, String conteudo, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecalho);
        alerta.setContentText(conteudo);
        alerta.showAndWait();
    }

    public static void mostrarErro(String cabecalho, String conteudo) {
        mostrarAlerta("Erro", cabecalho, conteudo, Alert.AlertType.ERROR);
    }

    public static void mostrarSucesso(String cabecalho, String conteudo) {
        mostrarAlerta("Sucesso", cabecalho, conteudo, Alert.AlertType.INFORMATION);
    }

    public static void mostrarAviso(String cabecalho, String conteudo) {
        mostrarAlerta("Aviso", cabecalho, conteudo, Alert.AlertType.WARNING);
    }
}
//.