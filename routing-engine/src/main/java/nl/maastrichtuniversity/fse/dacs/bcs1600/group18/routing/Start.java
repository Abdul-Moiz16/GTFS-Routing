package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing;

import com.gluonhq.maps.MapView;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Start extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Start.class.getResource("loader-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 655, 573);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}