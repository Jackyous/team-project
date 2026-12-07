package app;

import dataaccess.ApiPetImageDataAccessObject;
import dataaccess.DefaultGambleOutcomeGateway;
import dataaccess.EarnRewardCoinsDataAccessObject;
import dataaccess.FileBudgetDataAccessObject;
import dataaccess.FileGambleCoinDataAccessObject;
import dataaccess.FilePetDataAccessObject;
import dataaccess.FileTransactionDataAccessObject;
import dataaccess.FileUserDataAccessObject;
import dataaccess.GoogleDesktopIdentityGateway;
import dataaccess.InMemoryPetItemDataAccessObject;
import dataaccess.StoredPetDataAccessObject;
import entity.UserFactory;
import entity.Wallet;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.adoptpet.AdoptPetController;
import interfaceadapter.adoptpet.AdoptPetPresenter;
import interfaceadapter.adoptpet.AdoptPetViewModel;
import interfaceadapter.earnrewardcoins.EarnRewardCoinsController;
import interfaceadapter.earnrewardcoins.EarnRewardCoinsPresenter;
import interfaceadapter.earnrewardcoins.EarnRewardCoinsViewModel;
import interfaceadapter.frisbeegame.FrisbeeGameController;
import interfaceadapter.frisbeegame.FrisbeeGamePresenter;
import interfaceadapter.frisbeegame.FrisbeeGameViewModel;
import interfaceadapter.gamble.GambleController;
import interfaceadapter.gamble.GamblePresenter;
import interfaceadapter.gamble.GambleViewModel;
import interfaceadapter.getpetpicture.GetPetPictureController;
import interfaceadapter.getpetpicture.GetPetPicturePresenter;
import interfaceadapter.googlelogin.GoogleLoginController;
import interfaceadapter.interactwithpet.InteractWithPetController;
import interfaceadapter.interactwithpet.InteractWithPetPresenter;
import interfaceadapter.interactwithpet.InteractWithPetViewModel;
import interfaceadapter.loggedin.ChangePasswordController;
import interfaceadapter.loggedin.ChangePasswordPresenter;
import interfaceadapter.loggedin.LoggedInViewModel;
import interfaceadapter.loggedin.LoggedInViewModelListener;
import interfaceadapter.login.LoginController;
import interfaceadapter.login.LoginPresenter;
import interfaceadapter.login.LoginViewModel;
import interfaceadapter.logout.LogoutController;
import interfaceadapter.logout.LogoutPresenter;
import interfaceadapter.openpetshop.OpenPetShopController;
import interfaceadapter.openpetshop.OpenPetShopPresenter;
import interfaceadapter.petshop.PetShopViewModel;
import interfaceadapter.purchasepetitem.PurchasePetItemController;
import interfaceadapter.purchasepetitem.PurchasePetItemPresenter;
import interfaceadapter.recordtransaction.RecordTransactionController;
import interfaceadapter.recordtransaction.RecordTransactionPresenter;
import interfaceadapter.recordtransaction.RecordTransactionState;
import interfaceadapter.recordtransaction.RecordTransactionViewModel;
import interfaceadapter.setbudget.SetBudgetController;
import interfaceadapter.setbudget.SetBudgetPresenter;
import interfaceadapter.setbudget.SetBudgetState;
import interfaceadapter.setbudget.SetBudgetViewModel;
import interfaceadapter.signup.SignupController;
import interfaceadapter.signup.SignupPresenter;
import interfaceadapter.signup.SignupViewModel;
import interfaceadapter.transactionhistory.TransactionHistoryController;
import interfaceadapter.transactionhistory.TransactionHistoryPresenter;
import interfaceadapter.transactionhistory.TransactionHistoryViewModel;
import interfaceadapter.usepetitem.UsePetItemController;
import interfaceadapter.usepetitem.UsePetItemPresenter;
import interfaceadapter.viewbudgetprogress.ViewBudgetProgressController;
import interfaceadapter.viewbudgetprogress.ViewBudgetProgressPresenter;
import interfaceadapter.viewbudgetprogress.ViewBudgetProgressViewModel;
import java.awt.CardLayout;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.ExecutionException;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import usecase.adoptpet.AdoptPetInteractor;
import usecase.changepassword.ChangePasswordInputBoundary;
import usecase.changepassword.ChangePasswordInteractor;
import usecase.changepassword.ChangePasswordOutputBoundary;
import usecase.earnrewardcoins.EarnRewardCoinsInteractor;
import usecase.earnrewardcoins.EarnRewardCoinsStatusInteractor;
import usecase.frisbeegame.FrisbeeGameInteractor;
import usecase.gamble.GambleInteractor;
import usecase.getpetpicture.GetPetPictureInteractor;
import usecase.getpetpicture.GetPetPictureOutputBoundary;
import usecase.googlelogin.GoogleIdentityGateway;
import usecase.googlelogin.GoogleLoginInteractor;
import usecase.interactwithpet.InteractWithPetInteractor;
import usecase.login.LoginInputBoundary;
import usecase.login.LoginInteractor;
import usecase.login.LoginOutputBoundary;
import usecase.logout.LogoutInputBoundary;
import usecase.logout.LogoutInteractor;
import usecase.logout.LogoutOutputBoundary;
import usecase.openpetshop.OpenPetShopInteractor;
import usecase.purchasepetitem.PurchasePetItemInteractor;
import usecase.recordtransaction.RecordTransactionInputBoundary;
import usecase.recordtransaction.RecordTransactionInteractor;
import usecase.recordtransaction.RecordTransactionOutputBoundary;
import usecase.setbudget.SetBudgetInputBoundary;
import usecase.setbudget.SetBudgetInteractor;
import usecase.setbudget.SetBudgetOutputBoundary;
import usecase.signup.SignupInputBoundary;
import usecase.signup.SignupInteractor;
import usecase.signup.SignupOutputBoundary;
import usecase.transactionhistory.TransactionHistoryInteractor;
import usecase.usepetitem.UsePetItemInteractor;
import usecase.viewbudgetprogress.ViewBudgetProgressInteractor;
import view.AdoptPetView;
import view.EarnRewardCoinsView;
import view.FrisbeeGameView;
import view.GambleRulesetView;
import view.GambleView;
import view.InteractWithPetView;
import view.LoggedInView;
import view.LoginView;
import view.PetShopView;
import view.RecordTransactionView;
import view.SetBudgetView;
import view.SignupView;
import view.TransactionHistoryView;
import view.ViewBudgetProgressView;
import view.ViewManager;

/** Creates and connects the application views, controllers, and use cases. */
public class AppBuilder {
  private final JPanel cardPanel = new JPanel();
  private final CardLayout cardLayout = new CardLayout();
  final UserFactory userFactory = new UserFactory();
  final ViewManagerModel viewManagerModel = new ViewManagerModel();
  ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);
  final FileUserDataAccessObject userDataAccessObject =
      new FileUserDataAccessObject("users.csv", userFactory);

  private final FileBudgetDataAccessObject budgetDataAccessObject =
      new FileBudgetDataAccessObject("budgets.json");

  private final FileTransactionDataAccessObject transactionDataAccessObject =
      new FileTransactionDataAccessObject(userDataAccessObject, budgetDataAccessObject);

  private final Clock applicationClock = Clock.systemUTC();

  private final EarnRewardCoinsDataAccessObject rewardDataAccessObject =
      new EarnRewardCoinsDataAccessObject(transactionDataAccessObject, budgetDataAccessObject);

  private SignupView signupView;
  private SignupViewModel signupViewModel;
  private LoginViewModel loginViewModel;
  private LoggedInViewModel loggedInViewModel;
  private LoggedInView loggedInView;
  private LoginView loginView;
  private SwingWorker<String, Void> googleLoginWorker;
  private AdoptPetViewModel adoptPetViewModel;
  private InteractWithPetViewModel interactWithPetViewModel;

  private AdoptPetView adoptPetView;
  private InteractWithPetView interactWithPetView;

  private RecordTransactionView recordTransactionView;
  private RecordTransactionViewModel recordTransactionViewModel;

  private ViewBudgetProgressViewModel budgetProgressViewModel;
  private ViewBudgetProgressView budgetProgressView;
  private ViewBudgetProgressController budgetProgressController;
  private TransactionHistoryViewModel transactionHistoryViewModel;
  private TransactionHistoryView transactionHistoryView;
  private GambleViewModel gambleViewModel;
  private GambleView gambleView;
  private GambleRulesetView gambleRulesetView;

  //    private final EarnRewardCoinsDataAccessObject rewardDataAccessObject =
  //            new EarnRewardCoinsDataAccessObject();

  private PetShopViewModel petShopViewModel;
  private PetShopView petShopView;
  private SetBudgetViewModel setBudgetViewModel;
  private SetBudgetView setBudgetView;

  private FrisbeeGameView frisbeeGameView;
  private Rectangle windowBoundsBeforeFrisbee;
  private FrisbeeGameViewModel frisbeeGameViewModel;
  private Runnable refreshPetView;

  private final InMemoryPetItemDataAccessObject petItemDataAccessObject =
      new InMemoryPetItemDataAccessObject();

  private final StoredPetDataAccessObject petDataAccessObject =
      new StoredPetDataAccessObject(
          budgetDataAccessObject, petItemDataAccessObject, applicationClock);

  /** Initializes the application theme, layout, and shared dependencies. */
  public AppBuilder() {
    view.settings.ThemeManager.initialize();

    FilePetDataAccessObject oldPetStore = new FilePetDataAccessObject("pets.json");

    budgetDataAccessObject.migratePets(oldPetStore.getAllPets());

    budgetDataAccessObject.initializePetTimestamps(applicationClock.instant());

    // cardPanel is created before this constructor runs.
    SwingUtilities.updateComponentTreeUI(cardPanel);

    cardPanel.setLayout(cardLayout);
  }

  /** Creates and connects the signup view. */
  public AppBuilder addSignupView() {
    signupViewModel = new SignupViewModel();
    signupView = new SignupView(signupViewModel);
    cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
    return this;
  }

  /** Creates and connects the login view. */
  public AppBuilder addLoginView() {
    loginViewModel = new LoginViewModel();
    loginView = new LoginView(loginViewModel);
    cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
    return this;
  }

  /** Creates and connects the logged in view. */
  public AppBuilder addLoggedInView() {
    loggedInViewModel = new LoggedInViewModel();

    loggedInViewModel.addListener(
        new LoggedInViewModelListener() {
          @Override
          public void stateChanged() {
            String username = loggedInViewModel.getState().getUsername();

            if (username != null && !username.isBlank()) {
              rewardDataAccessObject.ensureUserExists(username, applicationClock.getZone());
            }
          }

          @Override
          public void passwordChanged() {
            // Changing a password doesn't affect reward registration.
          }
        });

    loggedInView = new LoggedInView(loggedInViewModel);
    cardPanel.add(loggedInView, LoggedInViewModel.VIEW_NAME);

    return this;
  }

  /** Creates and connects the adopt pet view. */
  public AppBuilder addAdoptPetView() {
    adoptPetViewModel = new AdoptPetViewModel();
    adoptPetView = new AdoptPetView(adoptPetViewModel);

    cardPanel.add(adoptPetView, AdoptPetViewModel.VIEW_NAME);
    return this;
  }

  /** Creates and connects the interact with pet view. */
  public AppBuilder addInteractWithPetView() {
    interactWithPetViewModel = new InteractWithPetViewModel();
    interactWithPetView = new InteractWithPetView(interactWithPetViewModel);

    cardPanel.add(interactWithPetView, InteractWithPetViewModel.VIEW_NAME);

    interactWithPetView.setBackAction(
        () -> {
          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    return this;
  }

  /** Creates and connects the pet shop view. */
  public AppBuilder addPetShopView() {
    petShopViewModel = new PetShopViewModel();
    petShopView = new PetShopView(petShopViewModel);

    cardPanel.add(petShopView, PetShopViewModel.VIEW_NAME);

    petShopView.setBackAction(
        () -> {
          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    return this;
  }

  /** Creates and connects the interact with pet use case. */
  public AppBuilder addInteractWithPetUseCase() {
    InteractWithPetPresenter presenter =
        new InteractWithPetPresenter(
            adoptPetViewModel,
            interactWithPetViewModel,
            viewManagerModel,
            message ->
                JOptionPane.showMessageDialog(
                    loggedInView, message, "Cannot Open Pet", JOptionPane.ERROR_MESSAGE));

    InteractWithPetInteractor interactor =
        new InteractWithPetInteractor(petDataAccessObject, presenter);

    InteractWithPetController controller = new InteractWithPetController(interactor);

    refreshPetView = () -> controller.execute(loggedInViewModel.getState().getUsername());

    loggedInView.setInteractWithPetController(controller);
    return this;
  }

  /** Creates and connects the signup use case. */
  public AppBuilder addSignupUseCase() {
    final SignupOutputBoundary signupOutputBoundary =
        new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
    final SignupInputBoundary userSignupInteractor =
        new SignupInteractor(userDataAccessObject, signupOutputBoundary, userFactory);

    SignupController controller = new SignupController(userSignupInteractor);
    signupView.setSignupController(controller);
    return this;
  }

  /** Creates and connects the login use case. */
  public AppBuilder addLoginUseCase() {
    final LoginOutputBoundary loginOutputBoundary =
        new LoginPresenter(viewManagerModel, loggedInViewModel, loginViewModel);
    final LoginInputBoundary loginInteractor =
        new LoginInteractor(userDataAccessObject, loginOutputBoundary);

    LoginController loginController = new LoginController(loginInteractor);
    loginView.setLoginController(loginController);
    loginView.setShowSignup(
        () -> {
          viewManagerModel.setState(SignupViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    return this;
  }

  /** Creates and connects the change password use case. */
  public AppBuilder addChangePasswordUseCase() {
    final ChangePasswordOutputBoundary changePasswordOutputBoundary =
        new ChangePasswordPresenter(loggedInViewModel);

    final ChangePasswordInputBoundary changePasswordInteractor =
        new ChangePasswordInteractor(
            userDataAccessObject, changePasswordOutputBoundary, userFactory);

    ChangePasswordController changePasswordController =
        new ChangePasswordController(changePasswordInteractor);
    loggedInView.setChangePasswordController(changePasswordController);
    return this;
  }

  /**
   * Adds the Logout Use Case to the application.
   *
   * @return this builder
   */
  public AppBuilder addLogoutUseCase() {
    final LogoutOutputBoundary logoutOutputBoundary =
        new LogoutPresenter(viewManagerModel, loggedInViewModel, loginViewModel);

    final LogoutInputBoundary logoutInteractor =
        new LogoutInteractor(userDataAccessObject, logoutOutputBoundary);

    final LogoutController logoutController = new LogoutController(logoutInteractor);
    loggedInView.setLogoutController(logoutController);
    return this;
  }

  /** Creates and connects the google login use case. */
  public AppBuilder addGoogleLoginUseCase() {
    String clientId = System.getenv("GOOGLE_OAUTH_CLIENT_ID");
    String clientSecret = System.getenv("GOOGLE_OAUTH_CLIENT_SECRET");
    if (clientId == null || clientId.isBlank() || clientSecret == null || clientSecret.isBlank()) {
      return this;
    }

    return addGoogleLoginUseCase(new GoogleDesktopIdentityGateway(clientId, clientSecret));
  }

  // Package visibility allows tests to supply an identity gateway without a browser.
  AppBuilder addGoogleLoginUseCase(GoogleIdentityGateway gateway) {
    LoginPresenter presenter =
        new LoginPresenter(viewManagerModel, loggedInViewModel, loginViewModel);
    loginView.setGoogleLoginCancelAction(
        () -> {
          SwingWorker<String, Void> pending = googleLoginWorker;
          if (pending != null) {
            // Invalidate first: an already queued completion must not start a session.
            googleLoginWorker = null;
            pending.cancel(true);
            loginView.setGoogleLoginPending(false);
            presenter.prepareFailView("Google sign-in cancelled. You can try again.");
          }
        });
    loginView.setGoogleLoginAction(
        () -> {
          if (googleLoginWorker != null) {
            return;
          }
          loginView.setGoogleLoginPending(true);
          googleLoginWorker =
              new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() throws Exception {
                  return gateway.authenticate();
                }

                @Override
                protected void done() {
                  if (googleLoginWorker != this) {
                    return;
                  }
                  googleLoginWorker = null;
                  loginView.setGoogleLoginPending(false);
                  try {
                    String subject = get();
                    // Commit the session on the EDT, serialized with cancellation.
                    new GoogleLoginController(
                            new GoogleLoginInteractor(
                                () -> subject, userDataAccessObject, presenter))
                        .execute();
                  } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    presenter.prepareFailView("Google sign-in was interrupted.");
                  } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message =
                        cause instanceof java.io.IOException
                            ? cause.getMessage()
                            : "Google sign-in could not finish. Try again.";
                    presenter.prepareFailView(message);
                  }
                }
              };
          googleLoginWorker.execute();
        });
    return this;
  }

  /** Creates and connects the record transaction view. */
  public AppBuilder addRecordTransactionView() {
    recordTransactionViewModel = new RecordTransactionViewModel();
    recordTransactionView = new RecordTransactionView(recordTransactionViewModel);

    cardPanel.add(recordTransactionView, RecordTransactionViewModel.VIEW_NAME);
    return this;
  }

  /** Creates and connects the record transaction use case. */
  public AppBuilder addRecordTransactionUseCase() {
    final RecordTransactionOutputBoundary presenter =
        new RecordTransactionPresenter(recordTransactionViewModel);

    final RecordTransactionInputBoundary interactor =
        new RecordTransactionInteractor(transactionDataAccessObject, presenter, applicationClock);

    final RecordTransactionController controller = new RecordTransactionController(interactor);

    recordTransactionView.setRecordTransactionController(controller);

    loggedInView.setShowRecordTransaction(
        () -> {
          // Start with a fresh form whenever this screen opens.
          recordTransactionViewModel.setState(new RecordTransactionState());
          recordTransactionViewModel.notifyStateChanged();

          viewManagerModel.setState(RecordTransactionViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    recordTransactionView.setBackAction(
        () -> {
          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    recordTransactionView.setBackAction(
        () -> {
          refreshBankSummary();

          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    return this;
  }

  /** Creates and connects the view budget progress view. */
  public AppBuilder addViewBudgetProgressView() {
    budgetProgressViewModel = new ViewBudgetProgressViewModel();
    budgetProgressView = new ViewBudgetProgressView(budgetProgressViewModel);
    cardPanel.add(budgetProgressView, ViewBudgetProgressViewModel.VIEW_NAME);
    return this;
  }

  /** Creates and connects the view budget progress use case. */
  public AppBuilder addViewBudgetProgressUseCase() {
    final ViewBudgetProgressPresenter presenter =
        new ViewBudgetProgressPresenter(budgetProgressViewModel);
    final ViewBudgetProgressInteractor interactor =
        new ViewBudgetProgressInteractor(
            transactionDataAccessObject, budgetDataAccessObject, presenter, applicationClock);
    final ViewBudgetProgressController controller = new ViewBudgetProgressController(interactor);
    budgetProgressView.setController(controller);
    budgetProgressController = controller;

    loggedInView.setShowBudgetProgress(
        () -> {
          controller.execute();
          viewManagerModel.setState(ViewBudgetProgressViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    budgetProgressView.setBackAction(
        () -> {
          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    return this;
  }

  /** Creates and connects the transaction history view. */
  public AppBuilder addTransactionHistoryView() {
    transactionHistoryViewModel = new TransactionHistoryViewModel();
    transactionHistoryView = new TransactionHistoryView(transactionHistoryViewModel);
    cardPanel.add(transactionHistoryView, TransactionHistoryViewModel.VIEW_NAME);
    return this;
  }

  /** Creates and connects the transaction history use case. */
  public AppBuilder addTransactionHistoryUseCase() {
    TransactionHistoryPresenter presenter =
        new TransactionHistoryPresenter(transactionHistoryViewModel);
    TransactionHistoryController controller =
        new TransactionHistoryController(
            new TransactionHistoryInteractor(
                transactionDataAccessObject, presenter, applicationClock));
    budgetProgressView.setHistoryAction(
        () -> {
          controller.execute();
          viewManagerModel.setState(TransactionHistoryViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    transactionHistoryView.setBackAction(
        () -> {
          // Recompute progress too, in case the UTC date changed while viewing history.
          budgetProgressController.execute();
          viewManagerModel.setState(ViewBudgetProgressViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    return this;
  }

  /** Creates and connects the get pet picture use case. */
  public AppBuilder addGetPetPictureUseCase() {
    ApiPetImageDataAccessObject imageDataAccess = new ApiPetImageDataAccessObject();

    GetPetPicturePresenter presenter = new GetPetPicturePresenter(adoptPetViewModel);

    GetPetPictureOutputBoundary uiOutput =
        new GetPetPictureOutputBoundary() {
          @Override
          public void prepareSuccessView(String imageUrl) {
            SwingUtilities.invokeLater(() -> presenter.prepareSuccessView(imageUrl));
          }

          @Override
          public void prepareFailView(String errorMessage) {
            SwingUtilities.invokeLater(() -> presenter.prepareFailView(errorMessage));
          }
        };

    GetPetPictureInteractor interactor = new GetPetPictureInteractor(imageDataAccess, uiOutput);

    GetPetPictureController controller = new GetPetPictureController(interactor);

    adoptPetView.setGetPetPictureController(controller);

    return this;
  }

  /** Creates and connects the adopt pet use case. */
  public AppBuilder addAdoptPetUseCase() {
    AdoptPetPresenter presenter =
        new AdoptPetPresenter(adoptPetViewModel, interactWithPetViewModel, viewManagerModel);

    AdoptPetInteractor interactor = new AdoptPetInteractor(petDataAccessObject, presenter);

    AdoptPetController controller = new AdoptPetController(interactor);
    adoptPetView.setAdoptPetController(controller);

    adoptPetView.setBackAction(
        () -> {
          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    return this;
  }

  /** Creates and connects the purchase pet item use case. */
  public AppBuilder addPurchasePetItemUseCase() {
    PurchasePetItemPresenter presenter = new PurchasePetItemPresenter(petShopViewModel);

    PurchasePetItemInteractor interactor =
        new PurchasePetItemInteractor(petItemDataAccessObject, budgetDataAccessObject, presenter);

    PurchasePetItemController controller = new PurchasePetItemController(interactor);

    petShopView.setPurchaseController(controller);

    return this;
  }

  /** Creates and connects the open pet shop use case. */
  public AppBuilder addOpenPetShopUseCase() {
    OpenPetShopPresenter presenter =
        new OpenPetShopPresenter(
            petShopViewModel,
            viewManagerModel,
            message ->
                JOptionPane.showMessageDialog(
                    loggedInView, message, "Cannot Open Shop", JOptionPane.ERROR_MESSAGE));

    OpenPetShopInteractor interactor =
        new OpenPetShopInteractor(budgetDataAccessObject, rewardDataAccessObject, presenter);

    OpenPetShopController controller = new OpenPetShopController(interactor);

    loggedInView.setOpenPetShopController(controller);

    return this;
  }

  /** Creates and connects the set budget view. */
  public AppBuilder addSetBudgetView() {
    setBudgetViewModel = new SetBudgetViewModel();
    setBudgetView = new SetBudgetView(setBudgetViewModel);
    cardPanel.add(setBudgetView, SetBudgetViewModel.VIEW_NAME);
    return this;
  }

  /** Creates and connects the set budget use case. */
  public AppBuilder addSetBudgetUseCase() {
    final SetBudgetOutputBoundary setBudgetOutputBoundary =
        new SetBudgetPresenter(viewManagerModel, setBudgetViewModel, loggedInViewModel);
    final SetBudgetInputBoundary setBudgetInteractor =
        new SetBudgetInteractor(budgetDataAccessObject, setBudgetOutputBoundary, applicationClock);

    final SetBudgetController controller = new SetBudgetController(setBudgetInteractor);
    setBudgetView.setSetBudgetController(controller);

    loggedInView.setShowSetBudget(
        () -> {
          String username = loggedInViewModel.getState().getUsername();

          SetBudgetState state = new SetBudgetState();
          state.setUsername(username);

          Wallet wallet = budgetDataAccessObject.getWallet(username);
          state.setBalanceInitialized(wallet != null);

          if (wallet != null) {
            // Balance setup is complete; no starting amount is requested.
            state.setBalance("");
          }

          setBudgetViewModel.setState(state);
          setBudgetViewModel.notifyStateChanged();

          viewManagerModel.setState(SetBudgetViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    setBudgetView.setShowLoggedIn(
        () -> {
          refreshBankSummary();

          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    return this;
  }

  /** Creates and connects the use pet item use case. */
  public AppBuilder addUsePetItemUseCase() {
    UsePetItemPresenter presenter = new UsePetItemPresenter(interactWithPetViewModel);

    UsePetItemInteractor interactor = new UsePetItemInteractor(petDataAccessObject, presenter);

    UsePetItemController controller = new UsePetItemController(interactor);

    interactWithPetView.setFeedAction(
        () -> {
          String username = loggedInViewModel.getState().getUsername();
          controller.execute(username, "basic_food");
        });

    interactWithPetView.setMedicineAction(
        () -> {
          String username = loggedInViewModel.getState().getUsername();
          controller.execute(username, "basic_medicine");
        });

    return this;
  }

  /** Creates and connects the frisbee game view. */
  public AppBuilder addFrisbeeGameView() {
    frisbeeGameViewModel = new FrisbeeGameViewModel();
    frisbeeGameView = new FrisbeeGameView(frisbeeGameViewModel);
    FrisbeeGamePresenter presenter =
        new FrisbeeGamePresenter(
            frisbeeGameViewModel,
            message ->
                SwingUtilities.invokeLater(
                    () ->
                        JOptionPane.showMessageDialog(
                            frisbeeGameView,
                            message,
                            "Round finished",
                            JOptionPane.INFORMATION_MESSAGE)));

    FrisbeeGameInteractor interactor = new FrisbeeGameInteractor(petDataAccessObject, presenter);

    FrisbeeGameController controller = new FrisbeeGameController(interactor);

    frisbeeGameView.setController(controller);
    cardPanel.add(frisbeeGameView, FrisbeeGameView.VIEW_NAME);

    interactWithPetView.setFrisbeeAction(
        () -> {
          frisbeeGameView.setUsername(loggedInViewModel.getState().getUsername());

          JFrame window = (JFrame) SwingUtilities.getWindowAncestor(cardPanel);

          // Remember the window before entering the game.
          windowBoundsBeforeFrisbee = new Rectangle(window.getBounds());

          // Find the usable area of this window's monitor.
          GraphicsConfiguration configuration = window.getGraphicsConfiguration();

          Rectangle screen = new Rectangle(configuration.getBounds());
          Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(configuration);

          screen.x += insets.left;
          screen.y += insets.top;
          screen.width -= insets.left + insets.right;
          screen.height -= insets.top + insets.bottom;

          viewManagerModel.setState(FrisbeeGameView.VIEW_NAME);
          viewManagerModel.notifyViewChanged();

          frisbeeGameView.setPetImage(interactWithPetView.getPetImage());

          window.setBounds(screen);
        });

    frisbeeGameView.setExitAction(
        () -> {
          frisbeeGameView.stopGame();

          JFrame window = (JFrame) SwingUtilities.getWindowAncestor(cardPanel);

          if (windowBoundsBeforeFrisbee != null) {
            window.setBounds(windowBoundsBeforeFrisbee);
          }

          refreshPetView.run();
        });

    return this;
  }

  /** Creates and connects the chat with pet use case. */
  public AppBuilder addChatWithPetUseCase() {
    PetChatWiring.install(
        interactWithPetView,
        interactWithPetViewModel,
        () -> loggedInViewModel.getState().getUsername());
    return this;
  }

  /** Creates and connects the gamble view. */
  public AppBuilder addGambleView() {
    gambleViewModel = new GambleViewModel();
    gambleView = new GambleView(gambleViewModel);
    cardPanel.add(gambleView, GambleViewModel.VIEW_NAME);
    gambleRulesetView =
        new GambleRulesetView(
            () -> {
              viewManagerModel.setState(GambleViewModel.VIEW_NAME);
              viewManagerModel.notifyViewChanged();
            });
    cardPanel.add(gambleRulesetView, GambleRulesetView.VIEW_NAME);
    gambleView.setRulesAction(
        () -> {
          viewManagerModel.setState(GambleRulesetView.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    return this;
  }

  /** Creates and connects the gamble use case. */
  public AppBuilder addGambleUseCase() {
    GamblePresenter presenter =
        new GamblePresenter(
            gambleViewModel,
            action -> {
              if (SwingUtilities.isEventDispatchThread()) {
                action.run();
              } else {
                SwingUtilities.invokeLater(action);
              }
            });
    GambleController controller =
        new GambleController(
            new GambleInteractor(
                new FileGambleCoinDataAccessObject(userDataAccessObject, budgetDataAccessObject),
                new DefaultGambleOutcomeGateway(),
                presenter));
    gambleView.setController(controller);
    loggedInView.setShowGamble(
        () -> {
          gambleView.resetForm();
          controller.load();
          viewManagerModel.setState(GambleViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    gambleView.setBackAction(
        () -> {
          String username = userDataAccessObject.getCurrentUsername();
          if (username != null && !username.isBlank()) {
            Wallet wallet = budgetDataAccessObject.getWallet(username);
            loggedInView.updateBankSummary(
                wallet == null ? null : wallet.getBalance(),
                budgetDataAccessObject.getCoinBalance(username));
          }
          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });
    return this;
  }

  /** Creates the application window and selects its initial view. */
  public JFrame build() {
    final JFrame application = new JFrame("My Virtual Pet");
    application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    application.add(cardPanel);
    // prevents the previous account’s reward status from appearing for another user.
    if (loggedInView != null) {
      installBankActions(application);
    }

    viewManagerModel.setState(LoginViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();

    view.settings.SettingsMenu.install(application);

    return application;
  }

  private void refreshBankSummary() {
    String username = userDataAccessObject.getCurrentUsername();

    if (username == null || username.isBlank()) {
      return;
    }

    ZoneId zone = applicationClock.getZone();

    rewardDataAccessObject.ensureUser(username, zone);

    // Convert an old undated budget only if this user needs migration.
    budgetDataAccessObject.migrateLegacyBudget(username, LocalDate.now(applicationClock));

    Wallet wallet = budgetDataAccessObject.getWallet(username);
    BigDecimal moneyBalance = null;

    if (wallet != null) {
      moneyBalance = wallet.getBalance();
    }

    loggedInView.updateBankSummary(moneyBalance, rewardDataAccessObject.getCoinBalance(username));
  }

  private void installBankActions(JFrame application) {
    loggedInView.setShowBank(this::refreshBankSummary);

    loggedInView.setShowRewards(
        () -> {
          String username = userDataAccessObject.getCurrentUsername();

          if (username == null || username.isBlank()) {
            return;
          }

          refreshBankSummary();

          EarnRewardCoinsViewModel viewModel = new EarnRewardCoinsViewModel();

          EarnRewardCoinsPresenter presenter = new EarnRewardCoinsPresenter(viewModel);

          EarnRewardCoinsInteractor claimInteractor =
              new EarnRewardCoinsInteractor(
                  rewardDataAccessObject, presenter, 10, applicationClock);

          EarnRewardCoinsStatusInteractor statusInteractor =
              new EarnRewardCoinsStatusInteractor(
                  rewardDataAccessObject, presenter, applicationClock);

          EarnRewardCoinsController controller =
              new EarnRewardCoinsController(claimInteractor, statusInteractor);

          EarnRewardCoinsView rewardView = new EarnRewardCoinsView(username, controller, viewModel);

          JDialog dialog = new JDialog(application, "Reward Coins", true);

          dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
          dialog.setContentPane(rewardView);
          dialog.pack();
          dialog.setLocationRelativeTo(application);

          // Modal: execution resumes here after the dialog closes.
          dialog.setVisible(true);

          refreshBankSummary();
        });
  }
}
