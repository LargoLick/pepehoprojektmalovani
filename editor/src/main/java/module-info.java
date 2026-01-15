module com.example.editor {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop; // prace s fotkama
    requires javafx.swing; // ukladani souboru

    opens com.example.editor to javafx.fxml;
    exports com.example.editor;
}