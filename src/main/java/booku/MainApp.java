package booku;

import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // PERUBAHAN PENTING: 
        // Menggunakan "/View/..." karena file FXML ada di folder View di root source
        Parent root = FXMLLoader.load(getClass().getResource("/booku/ui/views/AktivitasBuku1.fxml"));
        
        Scene scene = new Scene(root);
        stage.setTitle("Aktivitas Buku - TrialBookU");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}