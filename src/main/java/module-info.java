module com.numbermatch.externalsort {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.numbermatch.externalsort to javafx.fxml;
    exports com.numbermatch.externalsort;
}