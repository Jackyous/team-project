package use_case.load_categories;

import java.util.List;

/** Data access operations required to list the signed-in user's budget categories. */
public interface LoadCategoriesDataAccessInterface {

    /** Returns the signed-in account ID, or null if nobody is signed in. */
    String getCurrentUsername();

    /** Returns the category names in the order the user set them. */
    List<String> getCategoryNames(String accountId);
}