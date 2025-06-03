package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.net.URL;
import java.util.ResourceBundle;

public class helpController implements Initializable {

    @FXML
    private TextFlow HelpText;
    private String helpText = "Welcome to the Stopocalypse NowProgram" + "\n" + "\n" + "To find the information for a stop, click on it’s icon." + "\n" + "\n" + "To find the information on a route, either click your" + "\n" + "starting point and ending point or type the first and" +  "\n" + "last stations on the bars to the top left." + "\n" + "\n" + "If any stops are unavailable, mark them by selecting" + "\n" + "the Unav label in the drop down and clicking on the" + "\n" + "unavailable stop." + "\n" + "\n" + "To pin a location, select the Pin from the drop down" + "\n" + "and press anywhere.";
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        HelpText.getChildren().addAll(new Text(helpText));
    }
}
