package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Starts the Swing application on the event dispatch thread. */
public class Main {
    public static void main(String[] args) {
      System.setProperty("flatlaf.useNativeLibrary", "false");
      SwingUtilities.invokeLater(Main::showApplication);
    }

  private static void showApplication() {
    AppBuilder appBuilder = new AppBuilder();
    JFrame application =
        appBuilder
            .addLoginView()
            .addSignupView()
            .addLoggedInView()
            .addRecordTransactionView()
            .addViewBudgetProgressView()
            .addTransactionHistoryView()
            .addGambleView()
            .addSetBudgetView()
            .addSignupUseCase()
            .addLoginUseCase()
            .addChangePasswordUseCase()
            .addLogoutUseCase()
            .addGoogleLoginUseCase()
            .addRecordTransactionUseCase()
            .addViewBudgetProgressUseCase()
            .addTransactionHistoryUseCase()
            .addGambleUseCase()
            .addSetBudgetUseCase()
            .addAdoptPetView()
            .addInteractWithPetView()
            .addFrisbeeGameView()
            .addInteractWithPetUseCase()
            .addGetPetPictureUseCase()
            .addAdoptPetUseCase()
            .addPetShopView()
            .addPurchasePetItemUseCase()
            .addOpenPetShopUseCase()
            .addUsePetItemUseCase()
            .addChatWithPetUseCase()
            .build();

    application.pack();
    application.setLocationRelativeTo(null);
    application.setVisible(true);
  }
}
