package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class extraInfoController implements Initializable {

    @FXML
    private ChoiceBox<String> routeTypeChoiceBox;
    private String[] routeTypes = {"Shortest Travel Time", "Least Transfers"};
    public void getRouteTypeSelection(ActionEvent event) {
        String myRouteTypes = routeTypeChoiceBox.getValue();
    }

    @FXML
    private TextFlow extraInfoBox;
    private int numberOfStops;
    private int numberOfTransfers;
    private int numberofTranspMethods;
    private int totalEmissions;
    private String info = "Number of stops: " + numberOfStops + "\n" + "Number of transfers: " + numberOfTransfers + "\n" + "Number of transportation methods: " + numberofTranspMethods + "\n" + "Total Emissions: " + totalEmissions;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        routeTypeChoiceBox.getItems().addAll(routeTypes);
        routeTypeChoiceBox.setOnAction(this::getRouteTypeSelection);
        routeTypeChoiceBox.setValue("Sort Routing By");
        extraInfoBox.getChildren().addAll(new Text(info));
    }
}
