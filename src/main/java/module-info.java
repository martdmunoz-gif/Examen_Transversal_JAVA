module cl.duoc.ecostock {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.ecostock to javafx.fxml;
    exports cl.duoc.ecostock;
}