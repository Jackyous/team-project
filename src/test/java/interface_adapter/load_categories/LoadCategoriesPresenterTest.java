package interface_adapter.load_categories;

import interface_adapter.record_transaction.RecordTransactionViewModel;
import org.junit.jupiter.api.Test;
import use_case.load_categories.LoadCategoriesOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadCategoriesPresenterTest {
    private final RecordTransactionViewModel viewModel = new RecordTransactionViewModel();
    private final LoadCategoriesPresenter presenter = new LoadCategoriesPresenter(viewModel);

    @Test void successFillsTheListAndNotifies() {
        int[] notified = {0};
        viewModel.addListener(() -> notified[0]++);

        presenter.prepareSuccessView(new LoadCategoriesOutputData(List.of("Food", "Fun")));

        assertEquals(List.of("Food", "Fun"), viewModel.getState().getCategoryNames());
        assertEquals(1, notified[0]);
    }

    @Test void staleSelectionIsCleared() {
        viewModel.getState().setCategory("Rent");
        presenter.prepareSuccessView(new LoadCategoriesOutputData(List.of("Food")));
        assertEquals("", viewModel.getState().getCategory());
    }

    @Test void keptSelectionSurvives() {
        viewModel.getState().setCategory("Food");
        presenter.prepareSuccessView(new LoadCategoriesOutputData(List.of("Food")));
        assertEquals("Food", viewModel.getState().getCategory());
    }

    @Test void failureEmptiesTheListAndShowsTheError() {
        viewModel.getState().setCategoryNames(List.of("Food"));
        presenter.prepareFailView("Could not load your budget categories.");
        assertTrue(viewModel.getState().getCategoryNames().isEmpty());
        assertEquals("Could not load your budget categories.", viewModel.getState().getError());
    }
}