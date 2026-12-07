package view;

import java.awt.Component;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.KeyStroke;
import javax.swing.MenuElement;
import javax.swing.MenuSelectionManager;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/**
 * Keyboard shortcuts for buttons. Each call is one line in a view:
 *
 * <p>KeyShortcuts.bindEscape(this, backButton); // Esc = Back KeyShortcuts.bindEnter(this,
 * logInButton); // Enter = Log in KeyShortcuts.bindLetter(this, KeyEvent.VK_R, refreshButton); // R
 * = Refresh
 *
 * <p>A shortcut works anywhere in the window while its screen is showing, and does nothing when its
 * button is hidden or disabled. Letter shortcuts are ignored while the user is typing in a text
 * box, so "r" can still be typed.
 */
public final class KeyShortcuts {

  private KeyShortcuts() {}

  /** Esc presses the button. A menu or drop-down that is open gets Esc first. */
  public static void bindEscape(JComponent view, AbstractButton button) {
    bind(view, KeyEvent.VK_ESCAPE, button, false);
  }

  /**
   * Enter presses the button. If the keyboard is on a different button, Enter presses that one
   * instead, as people expect.
   */
  public static void bindEnter(JComponent view, AbstractButton button) {
    bind(view, KeyEvent.VK_ENTER, button, false);
  }

  /** A plain letter key such as KeyEvent.VK_R. Ignored while typing in a text box. */
  public static void bindLetter(JComponent view, int keyCode, AbstractButton button) {
    bind(view, keyCode, button, true);
  }

  private static void bind(
      JComponent view, int keyCode, AbstractButton button, boolean ignoreWhileTyping) {
    KeyStroke stroke = KeyStroke.getKeyStroke(keyCode, 0);
    String name =
        "shortcut-" + KeyEvent.getKeyText(keyCode) + "-" + System.identityHashCode(button);

    view.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(stroke, name);
    view.getActionMap()
        .put(
            name,
            new AbstractAction() {
              // When this says "disabled", Swing offers the key to other screens
              // and to the focused component instead, so nothing gets swallowed.
              @Override
              public boolean isEnabled() {
                if (!button.isShowing() || !button.isEnabled()) {
                  return false;
                }
                if (ignoreWhileTyping && typingInTextBox()) {
                  return false;
                }
                return !menuIsOpen();
              }

              @Override
              public void actionPerformed(ActionEvent event) {
                AbstractButton target = button;
                if (keyCode == KeyEvent.VK_ENTER) {
                  Component focused =
                      KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                  if (focused instanceof AbstractButton && focused.isEnabled()) {
                    target = (AbstractButton) focused;
                  }
                }
                target.doClick();
              }
            });
  }

  private static boolean typingInTextBox() {
    Component focused = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
    return focused instanceof JTextComponent && ((JTextComponent) focused).isEditable();
  }

  private static boolean menuIsOpen() {
    return MenuSelectionManager.defaultManager().getSelectedPath().length > 0;
  }

  /**
   * Tab opens the menu, and Tab again closes it. Tab keeps its normal job of moving between text
   * boxes, so a form can still be filled in with it. Call after the menu has been added to the menu
   * bar, and run the returned action when the window closes.
   */
  public static Runnable bindTabToMenu(Window window, JMenu menu) {
    KeyEventDispatcher dispatcher =
        event -> {
          if (event.getID() != KeyEvent.KEY_PRESSED
              || event.getKeyCode() != KeyEvent.VK_TAB
              || event.getModifiersEx() != 0) {
            return false;
          }
          Component source = event.getComponent();
          boolean inThisWindow =
              source == window
                  || (source != null && SwingUtilities.getWindowAncestor(source) == window);
          if (!inThisWindow
              || source instanceof JTextComponent
              || !(menu.getParent() instanceof JMenuBar)) {
            return false;
          }

          MenuSelectionManager manager = MenuSelectionManager.defaultManager();
          if (manager.getSelectedPath().length > 0) {
            manager.clearSelectedPath();
          } else {
            manager.setSelectedPath(
                new MenuElement[] {(JMenuBar) menu.getParent(), menu, menu.getPopupMenu()});
          }
          return true;
        };

    KeyboardFocusManager manager = KeyboardFocusManager.getCurrentKeyboardFocusManager();
    manager.addKeyEventDispatcher(dispatcher);
    return () -> manager.removeKeyEventDispatcher(dispatcher);
  }
}
