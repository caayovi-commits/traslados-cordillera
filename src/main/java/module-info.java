module cl.cordillera.traslados {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    // FXMLLoader necesita acceso reflexivo a los controladores (@FXML)
    opens cl.cordillera.traslados.controlador to javafx.fxml;
    // TableView/PropertyValueFactory puede leer el modelo
    opens cl.cordillera.traslados.modelo to javafx.base;

    exports cl.cordillera.traslados;
    exports cl.cordillera.traslados.controlador;
    exports cl.cordillera.traslados.modelo;
}
