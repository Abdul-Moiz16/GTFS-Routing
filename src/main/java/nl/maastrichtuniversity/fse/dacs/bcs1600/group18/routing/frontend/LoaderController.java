package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.RoutingEngine;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.Start;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GtfsService;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

import javax.sql.DataSource;

public class LoaderController {
    @FXML
    private TextField filePathField;
    @FXML
    private Button startButton;
    @FXML
    private ProgressBar loadingProgressBar;
    @FXML
    private Label statusLabel;

    private File selectedFile;
    private RoutingEngine routingEngine;
    private DaoFactory daoFactory;

    @FXML
    private void initialize() {
        // Initialize the routing engine service
        try {
            //routingEngine = new RoutingEngine();
            daoFactory=new DaoFactory();
            statusLabel.setText("Routing engine initialized. Please select a GTFS file.");
        } catch (Exception e) {
            statusLabel.setText("Error initializing routing engine: " + e.getMessage());
        }
    }

    @FXML
    private void handleBrowseButtonAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select GTFS Zip File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Zip Files", "*.zip")
        );
        
        selectedFile = fileChooser.showOpenDialog(filePathField.getScene().getWindow());
        if (selectedFile != null) {
            filePathField.setText(selectedFile.getAbsolutePath());
            startButton.setDisable(false);
            statusLabel.setText("File selected. Click 'Start Application' to proceed.");
        }
    }

    @FXML
    private void handleStartButtonAction(ActionEvent event) throws IOException{
        try{
            if (selectedFile == null) {
                statusLabel.setText("Please select a file first");
                return;
            }
    
            loadingProgressBar.setVisible(true);
            startButton.setDisable(true);
            statusLabel.setText("Loading GTFS data...");
            GtfsService gtfsService=new GtfsService(daoFactory);
            gtfsService.loadGtfsData(selectedFile.getAbsolutePath());
            openMainView();
    
        }catch(SQLException e){
            e.printStackTrace();
        }
        // String json=String.format("{\"load\":\"%s\"}", selectedFile.getAbsolutePath());
        
        // routingEngine.request(json)
        //     .thenAccept(success -> {
        //         Platform.runLater(() -> {
        //             statusLabel.setText("GTFS data loaded successfully!");
        //             try {
        //                 openMainView();
        //             } catch (IOException ex) {
        //                 statusLabel.setText("Error opening main view: " + ex.getMessage());
        //             }
        //         });
        //     })
        //     .exceptionally(ex -> {
        //         Platform.runLater(() -> {
        //             statusLabel.setText("Error loading GTFS data: " + ex.getMessage());
        //             startButton.setDisable(false);
        //             loadingProgressBar.setVisible(false);
        //         });
        //         return null;
        //     });
    }

    private void openMainView() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Start.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 655, 573);
        
        Stage currentStage = (Stage) startButton.getScene().getWindow();
        currentStage.setScene(scene);
        currentStage.setTitle("Routing Engine");
        
    }
}