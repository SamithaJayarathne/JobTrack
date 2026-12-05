module com.jobtrack.jobtrack {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.prefs;
    requires com.fasterxml.jackson.databind;

    opens com.jobtrack to javafx.fxml;
    opens com.jobtrack.model to javafx.base;
    exports com.jobtrack;
}