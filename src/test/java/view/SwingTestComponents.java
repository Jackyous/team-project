package view;

import javax.swing.JButton;
import java.awt.Component;
import java.awt.Container;

final class SwingTestComponents {
    private SwingTestComponents() { }

    static <T extends Component> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof Container) {
                T result = find((Container) child, type);
                if (result != null) return result;
            }
        }
        return null;
    }

    static JButton button(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton && text.equals(((JButton) child).getText())) return (JButton) child;
            if (child instanceof Container) {
                JButton result = button((Container) child, text);
                if (result != null) return result;
            }
        }
        return null;
    }
}
