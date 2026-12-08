module cl.duoc.ecostock {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.ecostock to javafx.fxml;
    exports cl.duoc.ecostock;
}