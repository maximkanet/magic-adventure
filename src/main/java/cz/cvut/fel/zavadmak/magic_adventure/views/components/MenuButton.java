package cz.cvut.fel.zavadmak.magic_adventure.views.components;

import javafx.scene.control.Button;

public class MenuButton extends Button {
    private String basicStyles = "-fx-background-color: none; -fx-font-size: 12pt; -fx-font-weight: normal;";
    private String hoverStyles = basicStyles + "-fx-font-weight: bolder;";

    public MenuButton(String text) {
        super(text);
        this.setStyle(basicStyles);

        MenuButton self = this;
        setOnMouseEntered((event) -> {
            self.setStyle(hoverStyles);
        });
        setOnMouseExited((event) -> {
            self.setStyle(basicStyles);
        });
    }

    @Override
    public void fire() {

    }

    public String getBasicStyles() {
        return basicStyles;
    }

    public String getHoverStyles() {
        return hoverStyles;
    }

    public void setHoverStyles(String styles) {
        hoverStyles = styles;
    }

    public void setBasicStyles(String styles) {
        basicStyles = styles;
    }
}
