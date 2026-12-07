package use_case.load_categories;

import java.util.List;

public class LoadCategoriesInteractor implements LoadCategoriesInputBoundary {
    private final LoadCategoriesDataAccessInterface dataAccess;
    private final LoadCategoriesOutputBoundary presenter;

    public LoadCategoriesInteractor(LoadCategoriesDataAccessInterface dataAccess,
                                    LoadCategoriesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        final String accountId = dataAccess.getCurrentUsername();
        if (accountId == null || accountId.isBlank()) {
            presenter.prepareFailView("Please sign in to load your categories.");
            return;
        }

        final List<String> names;
        try {
            names = dataAccess.getCategoryNames(accountId);
        }
        catch (RuntimeException exception) {
            presenter.prepareFailView("Could not load your budget categories.");
            return;
        }

        presenter.prepareSuccessView(new LoadCategoriesOutputData(names));
    }
}