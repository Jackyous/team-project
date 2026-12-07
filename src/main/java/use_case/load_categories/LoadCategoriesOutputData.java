package use_case.load_categories;

import java.util.List;

public class LoadCategoriesOutputData {
    private final List<String> categoryNames;

    public LoadCategoriesOutputData(List<String> categoryNames) {
        this.categoryNames = List.copyOf(categoryNames);
    }

    public List<String> getCategoryNames() {
        return categoryNames;
    }
}