module com.servitec.express.servitecexpress {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.servitec.express.servitecexpress to javafx.fxml;
    opens com.servitec.express.servitecexpress.controller to javafx.fxml;
    opens com.servitec.express.servitecexpress.model to javafx.base;

    exports com.servitec.express.servitecexpress;
    exports com.servitec.express.servitecexpress.model;
    exports com.servitec.express.servitecexpress.controller;
}